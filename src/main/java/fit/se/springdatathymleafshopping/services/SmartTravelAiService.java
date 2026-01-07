package fit.se.springdatathymleafshopping.services;

import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SmartTravelAiService {

    @Value("${spring.ai.gemini.api-key}")
    private String apiKey;

    @Autowired
    private TourRepository tourRepository; // Để lấy dữ liệu tour thật nạp cho AI

    private final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";

    public String getSmartResponse(String userQuestion) {
        RestTemplate restTemplate = new RestTemplate();
        String finalUrl = API_URL + apiKey;

        // 1. Lấy dữ liệu Tour từ Database để "Training nóng" cho AI
        List<Tour> tours = tourRepository.findAll();
        String tourData = tours.stream()
                .map(t -> String.format("- Tour: %s (Giá: %s, Điểm đến: %s, Chỗ trống: %d)",
                        t.getName(), t.getPrice(), t.getDestination(), t.getAvailableSlots()))
                .collect(Collectors.joining("\n"));

        // 2. Xây dựng Kịch bản (System Prompt) chặt chẽ
        String systemInstruction = String.format("""
            VAI TRÒ: Bạn là Trợ lý ảo thông minh của hệ thống 'Smart Travel'.
            
            DỮ LIỆU HIỆN CÓ CỦA HỆ THỐNG:
            %s
            
            QUY TẮC TRẢ LỜI (BẮT BUỘC):
            1. ƯU TIÊN DỮ LIỆU: Nếu khách hỏi về tour đi đâu, hãy kiểm tra "DỮ LIỆU HIỆN CÓ" ở trên. Nếu có tour phù hợp, hãy giới thiệu tên tour và giá cụ thể.
            2. KIẾN THỨC MỞ: Nếu khách hỏi kinh nghiệm du lịch chung (không mua tour), hãy tư vấn nhiệt tình, ngắn gọn.
            3. GIỚI HẠN (GUARDRAILS): Chỉ trả lời các câu hỏi liên quan đến Du lịch, Đặt vé, Địa điểm, Văn hóa.
               - Nếu khách hỏi về Code, Toán học, Chính trị, Nấu ăn... hãy từ chối khéo léo: "Xin lỗi, tôi chỉ là trợ lý du lịch nên không thể giải đáp vấn đề này."
            
            CÂU HỎI CỦA KHÁCH: "%s"
            """, tourData, userQuestion);

        // 3. Đóng gói JSON gửi đi
        Map<String, Object> part = new HashMap<>();
        part.put("text", systemInstruction);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", Collections.singletonList(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", Collections.singletonList(content));

        // 4. Gửi Request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(finalUrl, entity, Map.class);
            return extractResponse(response);
        } catch (Exception e) {
            e.printStackTrace();
            return "Hệ thống AI đang bận, vui lòng thử lại sau.";
        }
    }

    private String extractResponse(ResponseEntity<Map> response) {
        try {
            Map body = response.getBody();
            if (body != null && body.containsKey("candidates")) {
                List<Map> candidates = (List<Map>) body.get("candidates");
                if (!candidates.isEmpty()) {
                    Map contentRes = (Map) candidates.get(0).get("content");
                    List<Map> parts = (List<Map>) contentRes.get("parts");
                    return (String) parts.get(0).get("text");
                }
            }
        } catch (Exception e) {
            return "Lỗi đọc dữ liệu AI.";
        }
        return "Không có phản hồi.";
    }
}