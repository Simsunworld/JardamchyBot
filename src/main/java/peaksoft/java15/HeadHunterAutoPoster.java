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
    private static Set<String> postedIds = new HashSet<>(); // API IDлер үчүн
    private static Set<String> postedLinks = new HashSet<>(); // Шилтемелер үчүн
    private static Set<String> postedTitles = new HashSet<>(); // Тексттер үчүн

    private static final String BOT_TOKEN = "8480493930:AAH1XP_S4F7dLI6Gaw5cKVo4lqT78U2c9j4";
    private static final String CHAT_ID = "@devadskg";

    // Орто Азия өлкөлөрү: Кыргызстан (143), Казахстан (158), Өзбекстан (160)
    private static final String HH_API_URL = "https://api.hh.ru/vacancies?area=143&area=158&area=160&per_page=5&page=0";

    public static void main(String[] args) {
        System.out.println("🤖 HeadHunter AutoPoster иштеп жатат...");
        System.out.println("♾️ Тайм коюусуз, дайыма иштеген режим...");

        // Бесконечный цикл - тайм коюусуз иштөө үчүн
        while (true) {
            try {
                checkAndSend();
                // Кыска күтүү (мисалы, 10 секунд)
                Thread.sleep(10_000);
            } catch (InterruptedException e) {
                System.err.println("❌ Күтүү убагында ката: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("❌ Негизги ката: " + e.getMessage());
            }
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
        try {
            System.out.println("🔍 HeadHunter API аркылуу вакансиялар издөө...");

            URL url = new URL(HH_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "HH-AutoPoster/1.0");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            if (conn.getResponseCode() != 200) {
                System.err.println("❌ HH API ошибка: " + conn.getResponseCode());
                return;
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

                String location = "Кыргызстан";
                if (vacancy.has("area") && !vacancy.isNull("area")) {
                    JSONObject area = vacancy.getJSONObject("area");
                    location = area.getString("name");
                }

                // Өзгөчө уникалдуулук текшерүү
                String uniqueKey = title.toLowerCase() + "|" + company.toLowerCase();

                if (!postedIds.contains(id) && !postedLinks.contains(link) && !postedTitles.contains(uniqueKey)) {
                    String message = "🎯 Жаңы вакансия HeadHunter'дан!\n\n" +
                            "🏢 Компания: " + company + "\n" +
                            "💼 Вакансия: " + title + "\n" +
                            "📍 Локация: " + location + "\n" +
                            "💵 Айлык: " + salary + "\n" +
                            "🔗 Толук маалымат: " + link + "\n\n" +
                            "#headhunter #вакансия #кыргызстан";

                    if (sendToTelegram(message)) {
                        postedIds.add(id);
                        postedLinks.add(link);
                        postedTitles.add(uniqueKey);
                        System.out.println("✅ Вакансия жөнөтүлдү: " + title);
                    }
                }
            }

            System.out.println("⏳ API текшерүү бүттү. Жаңы вакансия: " + postedIds.size());

        } catch (Exception e) {
            System.err.println("❌ HH API катасы: " + e.getMessage());
        }
    }

    private static boolean sendToTelegram(String message) {
        try {
            String urlString = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            String data = "chat_id=" + CHAT_ID + "&text=" + URLEncoder.encode(message, "UTF-8");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(data.getBytes("UTF-8"));
            }

            int responseCode = conn.getResponseCode();
            return responseCode == 200;

        } catch (Exception e) {
            System.err.println("❌ Telegram'га жөнөтүүдө ката: " + e.getMessage());
            return false;
        }
    }
}