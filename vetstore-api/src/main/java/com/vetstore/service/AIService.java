package com.vetstore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {

    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${ai.gemini.model:gemini-2.5-flash}")
    private String geminiModel;

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public String consult(String prompt, String petInfo) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return "ChÃ o báº¡n! TÃ´i lÃ  BÃ¡c sÄ© ThÃº y AI táº¡i VetCare. Báº¡n hÃ£y chia sáº» tÃ¬nh tráº¡ng sá»©c khá»e hoáº·c triá»‡u chá»©ng cá»§a bÃ© thÃº cÆ°ng Ä‘á»ƒ tÃ´i há»— trá»£ nhÃ©!";
        }

        // Náº¿u cÃ³ Gemini API Key há»£p lá»‡, gá»i Google Gemini API
        if (geminiApiKey != null && !geminiApiKey.isBlank() && !geminiApiKey.equals("YOUR_GEMINI_API_KEY")) {
            try {
                String response = callGeminiApi(prompt, petInfo);
                if (response != null && !response.isBlank()) {
                    return response;
                }
            } catch (Exception ex) {
                log.warn("Gemini API call failed, fallback to local AI engine: {}", ex.getMessage());
            }
        }

        // Cháº¿ Ä‘á»™ AI ThÃº Y ChuyÃªn SÃ¢u TÃ­ch Há»£p (Expert Veterinary Rule Engine)
        return generateExpertVeterinaryResponse(prompt, petInfo);
    }

    private String callGeminiApi(String userPrompt, String petInfo) {
        try {
            String url = "https://generativelanguage.googleapis.com/v1beta/models/" 
                    + geminiModel + ":generateContent?key=" + geminiApiKey;

            String systemContext = "Báº¡n lÃ  BÃ¡c sÄ© ThÃº y AI cá»§a phÃ²ng khÃ¡m VetCare Clinic. "
                    + "HÃ£y tÆ° váº¥n táº­n tÃ¢m, khoa há»c vÃ  dá»… hiá»ƒu báº±ng tiáº¿ng Viá»‡t vá» tÃ¬nh tráº¡ng thÃº cÆ°ng, "
                    + "hÆ°á»›ng dáº«n sÆ¡ cá»©u an toÃ n táº¡i nhÃ  vÃ  khuyÃªn chá»§ nuÃ´i Ä‘áº·t lá»‹ch khÃ¡m náº¿u cáº§n thiáº¿t. "
                    + (petInfo != null && !petInfo.isBlank() ? "ThÃ´ng tin thÃº cÆ°ng: " + petInfo + ". " : "");

            Map<String, Object> textPart = Map.of("text", systemContext + "\nCÃ¢u há»i cá»§a khÃ¡ch: " + userPrompt);
            Map<String, Object> content = Map.of("parts", List.of(textPart));
            Map<String, Object> requestBody = Map.of("contents", List.of(content));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode candidates = root.path("candidates");
                if (candidates.isArray() && candidates.size() > 0) {
                    JsonNode textNode = candidates.get(0).path("content").path("parts").get(0).path("text");
                    return textNode.asText();
                }
            }
        } catch (Exception e) {
            log.error("Error invoking Gemini API: {}", e.getMessage());
        }
        return null;
    }

    private String generateExpertVeterinaryResponse(String question, String petInfo) {
        String q = question.toLowerCase();

        StringBuilder sb = new StringBuilder();
        sb.append("ðŸ¾ **[BÃ¡c sÄ© ThÃº Y AI VetCare]**\n\n");

        if (petInfo != null && !petInfo.isBlank()) {
            sb.append("ðŸ“‹ *Ghi nháº­n thÃ´ng tin bÃ©:* ").append(petInfo).append("\n\n");
        }

        if (q.contains("nÃ´n") || q.contains("Ã³i") || q.contains("bá»t tráº¯ng") || q.contains("bá»t vÃ ng")) {
            sb.append("âš ï¸ **Triá»‡u chá»©ng nÃ´n Ã³i á»Ÿ thÃº cÆ°ng:**\n")
              .append("- **NguyÃªn nhÃ¢n thÆ°á»ng gáº·p:** Ä‚n pháº£i dá»‹ váº­t, Ä‘á»•i thá»©c Äƒn Ä‘á»™t ngá»™t, viÃªm dáº¡ dÃ y ruá»™t, nhiá»…m kÃ½ sinh trÃ¹ng hoáº·c cÃ¡c bá»‡nh truyá»n nhiá»…m nguy hiá»ƒm (Parvovirus, Care á»Ÿ chÃ³, Giáº£m báº¡ch cáº§u á»Ÿ mÃ¨o).\n")
              .append("- **Xá»­ trÃ­ ban Ä‘áº§u táº¡i nhÃ :**\n")
              .append("  1. Táº¡m ngá»«ng cho Äƒn trong 6-8 tiáº¿ng Ä‘á»ƒ Ä‘Æ°á»ng ruá»™t nghá»‰ ngÆ¡i (chá»‰ Ä‘á»ƒ má»™t Ã­t nÆ°á»›c sáº¡ch).\n")
              .append("  2. Tuyá»‡t Ä‘á»‘i KHÃ”NG tá»± Ã½ cho uá»‘ng thuá»‘c háº¡ sá»‘t hay khÃ¡ng sinh cá»§a ngÆ°á»i (Paracetamol cá»±c Ä‘á»™c vá»›i mÃ¨o).\n")
              .append("  3. Theo dÃµi náº¿u bÃ© nÃ´n nhiá»u láº§n kÃ¨m lá» Ä‘á» hoáº·c Ä‘i ngoÃ i ra mÃ¡u: hÃ£y Ä‘Æ°a ngay Ä‘áº¿n VetCare Clinic Ä‘á»ƒ Ä‘Æ°á»£c truyá»n dá»‹ch vÃ  lÃ m xÃ©t nghiá»‡m test bá»‡nh.\n\n")
              .append("ðŸ‘‰ **Khuyáº¿n nghá»‹:** Báº¡n nÃªn Ä‘áº·t lá»‹ch **'KhÃ¡m tá»•ng quÃ¡t & SiÃªu Ã¢m Ä‘Æ°á»ng tiÃªu hÃ³a'** táº¡i VetCare.");
        } else if (q.contains("tiÃªu cháº£y") || q.contains("Ä‘i ngoÃ i") || q.contains("phÃ¢n lá»ng")) {
            sb.append("âš ï¸ **TÃ¬nh tráº¡ng tiÃªu cháº£y / Rá»‘i loáº¡n tiÃªu hÃ³a:**\n")
              .append("- Cáº§n Ä‘á» phÃ²ng máº¥t nÆ°á»›c nhanh, Ä‘áº·c biá»‡t lÃ  vá»›i chÃ³ mÃ¨o con dÆ°á»›i 6 thÃ¡ng tuá»•i.\n")
              .append("- Cung cáº¥p gÃ³i Ä‘iá»‡n giáº£i Oresol cho thÃº cÆ°ng (pha loÃ£ng Ä‘Ãºng tá»‰ lá»‡).\n")
              .append("- Cho Äƒn nháº¹ vá»›i á»©c gÃ  luá»™c xÃ© nhá» hoáº·c chÃ¡o nhuyá»…n khi tÃ¬nh tráº¡ng Ä‘Ã£ thuyÃªn giáº£m.\n")
              .append("- Náº¿u phÃ¢n cÃ³ láº«n mÃ¡u, mÃ¹i tanh ná»“ng hoáº·c bÃ© sá»‘t, cáº§n Ä‘áº¿n phÃ²ng khÃ¡m ngay láº­p tá»©c.");
        } else if (q.contains("bá» Äƒn") || q.contains("má»‡t") || q.contains("lá» Ä‘á»")) {
            sb.append("ðŸ©º **Dáº¥u hiá»‡u bá» Äƒn & má»‡t má»i:**\n")
              .append("- ThÃº cÆ°ng ráº¥t giá»i che giáº¥u bá»‡nh táº­t. Khi bÃ© Ä‘Ã£ bá» Äƒn trÃªn 24 giá», Ä‘Ã¢y lÃ  dáº¥u hiá»‡u cÆ¡ thá»ƒ Ä‘ang gáº·p váº¥n Ä‘á» (viÃªm há»ng, Ä‘au rÄƒng, sá»‘t, gan, tháº­n hoáº·c bá»‡nh ná»™i táº¡i).\n")
              .append("- Thá»­ hÃ¢m áº¥m thá»©c Äƒn cÃ³ mÃ¹i thÆ¡m háº¥p dáº«n (pate áº¥m) hoáº·c bÃ³n tá»«ng thÃ¬a nhá».\n")
              .append("- Kiá»ƒm tra nhiá»‡t Ä‘á»™ (náº¿u tai vÃ  mÅ©i bÃ© khÃ´, nÃ³ng rÃ¡t thÃ¬ bÃ© Ä‘ang sá»‘t).\n")
              .append("ðŸ‘‰ HÃ£y Ä‘áº·t lá»‹ch khÃ¡m sá»›m Ä‘á»ƒ bÃ¡c sÄ© kiá»ƒm tra vÃ  xÃ©t nghiá»‡m mÃ¡u náº¿u cáº§n thiáº¿t.");
        } else if (q.contains("tiÃªm") || q.contains("váº¯c xin") || q.contains("vaccine") || q.contains("dáº¡i")) {
            sb.append("ðŸ’‰ **Lá»‹ch tiÃªm phÃ²ng chuáº©n cho thÃº cÆ°ng:**\n")
              .append("- **ChÃ³ con:**\n")
              .append("  + 6 - 8 tuáº§n tuá»•i: MÅ©i 1 (váº¯c xin 5 bá»‡nh).\n")
              .append("  + 9 - 11 tuáº§n tuá»•i: MÅ©i 2 (váº¯c xin 7 bá»‡nh).\n")
              .append("  + 12 - 14 tuáº§n tuá»•i: MÅ©i 3 + TiÃªm phÃ²ng Dáº¡i.\n")
              .append("- **MÃ¨o:** TiÃªm váº¯c xin 4 bá»‡nh (mÅ©i 1 lÃºc 8 tuáº§n tuá»•i, nháº¯c láº¡i sau 3-4 tuáº§n) vÃ  tiÃªm phÃ²ng Dáº¡i.\n")
              .append("- **LÆ°u Ã½:** TrÆ°á»›c khi tiÃªm cáº§n táº©y giun vÃ  Ä‘áº£m báº£o bÃ© hoÃ n toÃ n khá»e máº¡nh, khÃ´ng sá»‘t.");
        } else if (q.contains("rá»¥ng lÃ´ng") || q.contains("ngá»©a") || q.contains("gÃ£i") || q.contains("ve") || q.contains("ráº­n") || q.contains("náº¥m")) {
            sb.append("ðŸ§´ **ChÄƒm sÃ³c da liá»…u & Váº¥n Ä‘á» ve ráº­n:**\n")
              .append("- Dáº¥u hiá»‡u gÃ£i liÃªn tá»¥c, rá»¥ng lÃ´ng tá»«ng máº£ng trÃ²n thÆ°á»ng do **Náº¥m da (Microsporum canis)** hoáº·c **KÃ½ sinh trÃ¹ng Demodex/Gháº» Sarcoptes**.\n")
              .append("- NÃªn sá»­ dá»¥ng thuá»‘c nhá» gÃ¡y Ä‘á»‹nh ká»³ (nhÆ° Bravecto, Nexgard, Revolution).\n")
              .append("- Táº¯m báº±ng sá»¯a táº¯m dÆ°á»£c liá»‡u trá»‹ náº¥m chuyÃªn dá»¥ng 1-2 láº§n/tuáº§n, sáº¥y tháº­t khÃ´ lÃ´ng sau khi táº¯m.\n")
              .append("ðŸ‘‰ Äáº·t ngay gÃ³i **'KhÃ¡m da liá»…u & Soi kÃ­nh vi khuáº©n'** hoáº·c dá»‹ch vá»¥ **'Spa & Cáº¯t tá»‰a lÃ´ng'** táº¡i VetCare.");
        } else if (q.contains("triá»‡t sáº£n") || q.contains("thiáº¿n") || q.contains("Ä‘áº»")) {
            sb.append("âœ‚ï¸ **TÆ° váº¥n Triá»‡t sáº£n thÃº cÆ°ng:**\n")
              .append("- Äá»™ tuá»•i thÃ­ch há»£p nháº¥t Ä‘á»ƒ triá»‡t sáº£n: Tá»« 6 - 9 thÃ¡ng tuá»•i (trÆ°á»›c chu ká»³ Ä‘á»™ng dá»¥c Ä‘áº§u tiÃªn).\n")
              .append("- **Lá»£i Ã­ch:** Giáº£m nguy cÆ¡ ung thÆ° tinh hoÃ n, viÃªm tá»­ cung tÃ­ch má»§ (Pyometra), giáº£m tÃ¬nh tráº¡ng Ä‘i tiá»ƒu Ä‘Ã¡nh dáº¥u lÃ£nh thá»• hoáº·c bá» nhÃ  Ä‘i tÃ¬m báº¡n tÃ¬nh.\n")
              .append("- Cáº§n nhá»‹n Äƒn 8-12 tiáº¿ng trÆ°á»›c ca pháº«u thuáº­t gÃ¢y mÃª.\n")
              .append("ðŸ‘‰ VetCare cung cáº¥p gÃ³i pháº«u thuáº­t gÃ¢y mÃª khÃ­ dung an toÃ n tuyá»‡t Ä‘á»‘i cho bÃ©.");
        } else {
            sb.append("Cáº£m Æ¡n báº¡n Ä‘Ã£ há»i vá»: *\"").append(question).append("\"*.\n\n")
              .append("Äá»ƒ chÄƒm sÃ³c bÃ© thÃº cÆ°ng má»™t cÃ¡ch tá»‘t nháº¥t, phÃ²ng khÃ¡m VetCare luÃ´n cÃ³ Ä‘á»™i ngÅ© bÃ¡c sÄ© trá»±c 24/7 vá»›i Ä‘áº§y Ä‘á»§ trang thiáº¿t bá»‹ xÃ©t nghiá»‡m mÃ¡u, chá»¥p X-quang, siÃªu Ã¢m vÃ  pháº«u thuáº­t.\n")
              .append("Báº¡n cÃ³ thá»ƒ Ä‘áº·t lá»‹ch háº¹n trá»±c tiáº¿p trÃªn website Ä‘á»ƒ chá»n bÃ¡c sÄ© vÃ  thá»i gian khÃ¡m thuáº­n tiá»‡n nháº¥t nhÃ©!");
        }

        sb.append("\n\nðŸ“ž *Hotline há»— trá»£ kháº©n cáº¥p:* 1900 888 999 | ðŸ¥ *PhÃ²ng khÃ¡m VetCare: 123 Nguyá»…n VÄƒn Cá»«, Quáº­n 5, TP.HCM*");
        return sb.toString();
    }
}


