package peaksoft.java15;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class HeadHunterAutoPoster {

    private static Set<String> postedIds = new HashSet<>();
    private static Set<String> postedLinks = new HashSet<>();
    private static Set<String> postedTitles = new HashSet<>();

    // Түз эле коддо кошуу
    private static final String BOT_TOKEN = "8480493930:AAH1XP_S4F7dLI6Gaw5cKVo4lqT78U2c9j4";
    private static final String CHAT_ID = "@devadskg"; // же чыныгы chat_id

    // Орто Азия өлкөлөрүнүн аймак коддору
    private static final String[] AREA_IDS = {"417", "398", "860", "795", "762"};

    public static void main(String[] args) {
        System.out.println("=== 🤖 JardamchyBot иштеп баштады ===");
        System.out.println("🤖 Бот: " + BOT_TOKEN.substring(0, 10) + "...");
        System.out.println("💬 Чат: " + CHAT_ID);

        // Тест кат жөнөтүү
        testTelegramConnection();

        System.out.println("♾️ Тайм коюусуз, дайыма иштеген режим...");

        while (true) {
            try {
                checkAndSend();
                Thread.sleep(60000); // 60 секунд күтүү
            } catch (InterruptedException e) {
                System.err.println("❌ Күтүү убагында ката: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("❌ Негизги ката: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private static void testTelegramConnection() {
        System.out.println("🧪 Telegram тест жүргүзүү...");

        String testMessage = "🤖 JardamchyBot иштеп жатат!\n" +
                "📍 Убакыт: " + java.time.LocalDateTime.now() + "\n" +
                "✅ Тест кат ийгиликтүү жетти!";

        if (sendToTelegram(testMessage)) {
            System.out.println("✅ Тест кат ийгиликтүү жөнөтүлдү!");
        } else {
            System.out.println("❌ Тест кат жөнөтүлгөн жок!");
        }
    }

    public static void checkAndSend() {
        try {
            checkAndSendViaAPI();
        } catch (Exception e) {
            System.err.println("❌ Негизги ката: " + e.getMessage());
        }
    }

    private static void checkAndSendViaAPI() {
        int newVacancies = 0;

        for (String areaId : AREA_IDS) {
            try {
                System.out.println("🔍 HeadHunter API аркылуу вакансиялар издөө (area: " + areaId + ")...");

                String apiUrl = "https://api.hh.ru/vacancies?area=" + areaId + "&per_page=10&page=0";
                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "JardamchyBot/1.0");
                conn.setRequestProperty("Accept", "application/json");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                int responseCode = conn.getResponseCode();
                System.out.println("HH API Response code: " + responseCode);

                if (responseCode != 200) {
                    System.err.println("❌ HH API катасы: " + responseCode);
                    continue;
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONArray vacancies = jsonResponse.getJSONArray("items");

                for (int i = 0; i < vacancies.length(); i++) {
                    JSONObject vacancy = vacancies.getJSONObject(i);

                    String title = vacancy.getString("name");
                    String link = vacancy.getString("alternate_url");
                    String id = vacancy.getString("id");

                    JSONObject employer = vacancy.getJSONObject("employer");
                    String company = employer.getString("name");

                    String salary = "Айлык белгисиз";
                    if (vacancy.has("salary") && !vacancy.isNull("salary")) {
                        JSONObject salaryObj = vacancy.getJSONObject("salary");
                        if (salaryObj != null) {
                            String from = salaryObj.optString("from", "");
                            String to = salaryObj.optString("to", "");
                            String currency = salaryObj.optString("currency", "");

                            if (!from.isEmpty() && !to.isEmpty()) {
                                salary = from + " - " + to + " " + currency;
                            } else if (!from.isEmpty()) {
                                salary = from + " " + currency;
                            } else if (!to.isEmpty()) {
                                salary = to + " " + currency;
                            }
                        }
                    }

                    String location = "Орто Азия";
                    if (vacancy.has("area") && !vacancy.isNull("area")) {
                        JSONObject area = vacancy.getJSONObject("area");
                        location = area.getString("name");
                    }

                    String uniqueKey = title.toLowerCase() + "|" + company.toLowerCase();

                    if (!postedIds.contains(id) && !postedLinks.contains(link) && !postedTitles.contains(uniqueKey)) {
                        String message = "🎯 Жаңы вакансия HeadHunter'дан!\n\n" +
                                "🏢 Компания: " + company + "\n" +
                                "💼 Вакансия: " + title + "\n" +
                                "📍 Локация: " + location + "\n" +
                                "💵 Айлык: " + salary + "\n" +
                                "🔗 Толук маалымат: " + link + "\n\n" +
                                "#вакансия #CentralAsia #JardamchyBot";

                        if (sendToTelegram(message)) {
                            postedIds.add(id);
                            postedLinks.add(link);
                            postedTitles.add(uniqueKey);
                            System.out.println("✅ Вакансия жөнөтүлдү: " + title);
                            newVacancies++;

                            // Вакансиялар ортосунда кыска күтүү
                            Thread.sleep(1000);
                        }
                    }
                }

                // Аймактар ортосунда кыска күтүү
                Thread.sleep(2000);

            } catch (Exception e) {
                System.err.println("❌ HH API катасы: " + e.getMessage());
            }
        }

        System.out.println("✅ API текшерүү бүттү. Жаңы вакансиялар: " + newVacancies);
    }

    private static boolean sendToTelegram(String message) {
        try {
            String urlString = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("User-Agent", "JardamchyBot/1.0");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);

            String postData = "chat_id=" + CHAT_ID +
                    "&text=" + URLEncoder.encode(message, "UTF-8") +
                    "&parse_mode=HTML";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(postData.getBytes("UTF-8"));
            }

            int responseCode = conn.getResponseCode();

            if (responseCode != 200) {
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                String errorLine;
                StringBuilder errorResponse = new StringBuilder();
                while ((errorLine = errorReader.readLine()) != null) {
                    errorResponse.append(errorLine);
                }
                errorReader.close();
                System.err.println("❌ Telegram error: " + errorResponse.toString());
                return false;
            }

            return true;

        } catch (Exception e) {
            System.err.println("❌ Telegram'га жөнөтүүдө ката: " + e.getMessage());
            return false;
        }
    }
}