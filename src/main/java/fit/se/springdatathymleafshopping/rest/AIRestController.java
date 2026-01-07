package fit.se.springdatathymleafshopping.rest;

import fit.se.springdatathymleafshopping.entities.Tour;
import fit.se.springdatathymleafshopping.repositories.TourRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/ai")
public class AIRestController {

    @Autowired
    private TourRepository tourRepository;

    // DANH SÁCH TỪ KHÓA BỊ CẤM (BLACKLIST)
    private static final List<String> SENSITIVE_KEYWORDS = List.of(
            "admin", "quản trị", "mật khẩu", "password",
            "doanh thu", "lãi", "lỗ", "lương", "chi phí",
            "khách khác", "danh sách khách", "sdt khách", "số điện thoại khách",
            "database", "cơ sở dữ liệu", "sql", "hack"
    );

    @GetMapping("/chat")
    public ResponseEntity<?> chatWithAI(@RequestParam("prompt") String prompt) {
        String question = prompt.toLowerCase().trim();

        // --- 1. LỚP BẢO MẬT (SECURITY LAYER) ---
        // Nếu câu hỏi chứa từ nhạy cảm -> Chặn ngay
        for (String keyword : SENSITIVE_KEYWORDS) {
            if (question.contains(keyword)) {
                return ResponseEntity.ok(Map.of(
                        "botAnswer", "⛔ Xin lỗi, mình là Trợ lý du lịch nên không được phép tiết lộ thông tin nội bộ (Admin, Doanh thu, Khách hàng...). Bạn hỏi về Tour đi!",
                        "tours", Collections.emptyList()
                ));
            }
        }

        // --- 2. LỚP KIỂM TRA CHỦ ĐỀ (TOPIC CHECK) ---
        // Nếu hỏi linh tinh không liên quan đến du lịch
        if (!isTravelRelated(question)) {
            return ResponseEntity.ok(Map.of(
                    "botAnswer", "😅 Câu này hóc búa quá! Mình chỉ được đào tạo chuyên sâu về DU LỊCH thôi. Bạn hỏi mình về 'Tour đi biển', 'Giá vé' hay 'Kinh nghiệm đi phượt' nhé?",
                    "tours", Collections.emptyList()
            ));
        }

        // --- 3. XỬ LÝ LOGIC TÌM KIẾM (Giữ nguyên logic thông minh cũ) ---
        List<Tour> allTours = tourRepository.findAll();
        List<Tour> resultTours = new ArrayList<>(allTours);
        StringBuilder botReasoning = new StringBuilder();

        // 3.1. Lọc Địa điểm
        List<Tour> locationMatches = resultTours.stream()
                .filter(t -> question.contains(t.getDestination().toLowerCase())
                        || question.contains(t.getName().toLowerCase()))
                .collect(Collectors.toList());
        if (!locationMatches.isEmpty()) {
            resultTours = locationMatches;
            botReasoning.append("Mình đã tìm thấy tour đúng địa điểm bạn thích. ");
        }

        // 3.2. Lọc Ngân sách
        Double budget = extractBudget(question);
        if (budget > 0) {
            resultTours = resultTours.stream().filter(t -> t.getPrice().doubleValue() <= budget).collect(Collectors.toList());
            botReasoning.append("Đã lọc tour giá dưới ").append(formatMoney(budget)).append(". ");
        }

        // 3.3. Lọc Số người
        int people = extractPeopleCount(question);
        if (people > 0) {
            resultTours = resultTours.stream().filter(t -> t.getAvailableSlots() >= people).collect(Collectors.toList());
            botReasoning.append("Đủ chỗ cho ").append(people).append(" người. ");
        }

        // --- 4. TRẢ LỜI ---
        String finalAnswer;
        if (resultTours.isEmpty()) {
            finalAnswer = "Tiếc quá, mình không tìm thấy tour nào khớp với yêu cầu chi tiết này. Bạn thử tìm tiêu chí khác xem sao?";
        } else {
            finalAnswer = (botReasoning.length() > 0 ? botReasoning.toString() : analyzeIntent(question))
                    + "\nDưới đây là gợi ý tốt nhất cho bạn:";
        }

        return ResponseEntity.ok(Map.of("botAnswer", finalAnswer, "tours", resultTours));
    }

    // --- HÀM PHỤ TRỢ: Kiểm tra câu hỏi có liên quan du lịch không ---
    private boolean isTravelRelated(String text) {
        // Danh sách từ khóa chấp nhận
        List<String> validTopics = List.of(
                "tour", "du lịch", "đi chơi", "biển", "núi", "đảo", "giá", "tiền", "book", "đặt",
                "vé", "xe", "máy bay", "ăn", "ngủ", "khách sạn", "lịch trình", "tư vấn", "gợi ý",
                "xin chào", "hello", "hi", "bạn là ai", "ở đâu", "đà nẵng", "hà nội", "sài gòn" // ... thêm các địa danh
        );

        // Nếu câu hỏi chứa ít nhất 1 từ khóa hợp lệ -> OK
        return validTopics.stream().anyMatch(text::contains);
    }

    // (Giữ nguyên các hàm extractBudget, extractPeopleCount, formatMoney cũ của bạn ở đây...)
    // ...
    private String analyzeIntent(String question) {
        if (question.contains("xin chào")) return "Chào bạn! Mình có thể giúp bạn tìm tour theo địa điểm, giá tiền hoặc số lượng người đi.";
        return "Dưới đây là các tour nổi bật:";
    }

    private Double extractBudget(String text) {
        Pattern pMillion = Pattern.compile("(\\d+)\\s*(triệu|tr)");
        Matcher mMillion = pMillion.matcher(text);
        if (mMillion.find()) return Double.parseDouble(mMillion.group(1)) * 1000000;
        Pattern pThousand = Pattern.compile("(\\d+)\\s*(k|nghìn)");
        Matcher mThousand = pThousand.matcher(text);
        if (mThousand.find()) return Double.parseDouble(mThousand.group(1)) * 1000;
        return 0.0;
    }

    private int extractPeopleCount(String text) {
        Pattern pPeople = Pattern.compile("(\\d+)\\s*(người|khách|vé)");
        Matcher mPeople = pPeople.matcher(text);
        if (mPeople.find()) return Integer.parseInt(mPeople.group(1));
        return 0;
    }

    private String formatMoney(Double amount) {
        return NumberFormat.getCurrencyInstance(new Locale("vi", "VN")).format(amount);
    }
}