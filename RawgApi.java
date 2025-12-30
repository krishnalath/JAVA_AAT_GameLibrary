import java.util.*;
import java.net.*;
import java.io.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import com.google.gson.*;

public class RawgApi {

    private static final String API_KEY = "f988f0132b7e4bf0a52eb11f23b36ddd";

    public static class GameInfo {
        public int id;
        public String name;
        public String siteUrl;
        public String imageUrl;
        public ImageIcon imageIcon;
        public String description;

        public GameInfo(int id, String name, String imageUrl) {
            this.id = id;
            this.name = name;
            this.imageUrl = imageUrl;
            this.siteUrl = null;
            this.imageIcon = null;
            this.description = null;
        }
    }

    // STEP 1: Get Top Games (id + name + image)
    public static ArrayList<GameInfo> getTop10ByGenre(String genre) {
        ArrayList<GameInfo> list = new ArrayList<>();
        try {
            String urlStr =
                "https://api.rawg.io/api/games?key=" + API_KEY +
                "&genres=" + genre +
                "&page_size=10&ordering=-added";

            URL url = new URL(urlStr);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", "Mozilla/5.0");

            BufferedReader br =
                new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null)
                sb.append(line);
            br.close();

            JsonObject root =
                JsonParser.parseString(sb.toString()).getAsJsonObject();
            JsonArray games = root.getAsJsonArray("results");

            for (int i = 0; i < games.size(); i++) {
                JsonObject g = games.get(i).getAsJsonObject();
                int id = g.get("id").getAsInt();
                String name = g.get("name").getAsString();

                String imageUrl = null;
                if (g.has("background_image") && !g.get("background_image").isJsonNull()) {
                    imageUrl = g.get("background_image").getAsString();
                }

                GameInfo gameInfo = new GameInfo(id, name, imageUrl);

                if (g.has("website") && !g.get("website").isJsonNull()) {
                    String w = g.get("website").getAsString();
                    if (w != null && !w.isEmpty()) {
                        gameInfo.siteUrl = w;
                    }
                }

                if (imageUrl != null) {
                    loadImageIcon(gameInfo);
                }

                list.add(gameInfo);
            }
        } catch (Exception e) {
            System.out.println("List API error: " + e.getMessage());
        }
        return list;
    }

    // Load and resize image icon
    private static void loadImageIcon(GameInfo gameInfo) {
        try {
            URL url = new URL(gameInfo.imageUrl);
            BufferedImage img = ImageIO.read(url);
            if (img != null) {
                Image scaledImg = img.getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                gameInfo.imageIcon = new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            System.out.println("Image load error for " + gameInfo.name + ": " + e.getMessage());
        }
    }

    // STEP 2: Fetch official site + overview description using game ID
    public static GameInfo getDetails(GameInfo game) {
        try {
            String detailsUrlStr =
                "https://api.rawg.io/api/games/" + game.id + "?key=" + API_KEY;

            URL detailsUrl = new URL(detailsUrlStr);
            HttpURLConnection conDetails = (HttpURLConnection) detailsUrl.openConnection();
            conDetails.setRequestMethod("GET");
            conDetails.setRequestProperty("User-Agent", "Mozilla/5.0");

            BufferedReader brDetails =
                new BufferedReader(new InputStreamReader(conDetails.getInputStream()));
            StringBuilder sbDetails = new StringBuilder();
            String lineD;
            while ((lineD = brDetails.readLine()) != null)
                sbDetails.append(lineD);
            brDetails.close();

            JsonObject detailsRoot =
                JsonParser.parseString(sbDetails.toString()).getAsJsonObject();

            if (detailsRoot.has("website") && !detailsRoot.get("website").isJsonNull()) {
                String website = detailsRoot.get("website").getAsString();
                if (website != null && !website.isEmpty()) {
                    game.siteUrl = website;
                }
            }

            if (detailsRoot.has("description_raw") &&
                !detailsRoot.get("description_raw").isJsonNull()) {
                String desc = detailsRoot.get("description_raw").getAsString();
                if (desc != null && !desc.isEmpty()) {
                    desc = desc.trim();
                    if (desc.length() > 400) {
                        desc = desc.substring(0, 397) + "...";
                    }
                    game.description = desc;
                }
            }

            if (game.siteUrl == null || game.siteUrl.isEmpty()) {
                String storesUrlStr =
                    "https://api.rawg.io/api/games/" + game.id +
                    "/stores?key=" + API_KEY;

                URL storesUrl = new URL(storesUrlStr);
                HttpURLConnection conStores = (HttpURLConnection) storesUrl.openConnection();
                conStores.setRequestMethod("GET");
                conStores.setRequestProperty("User-Agent", "Mozilla/5.0");

                BufferedReader brStores =
                    new BufferedReader(new InputStreamReader(conStores.getInputStream()));
                StringBuilder sbStores = new StringBuilder();
                String lineS;
                while ((lineS = brStores.readLine()) != null)
                    sbStores.append(lineS);
                brStores.close();

                JsonObject storesRoot =
                    JsonParser.parseString(sbStores.toString()).getAsJsonObject();
                JsonArray stores = storesRoot.getAsJsonArray("results");
                if (stores.size() > 0) {
                    JsonObject s = stores.get(0).getAsJsonObject();
                    if (s.has("url") && !s.get("url").isJsonNull()) {
                        game.siteUrl = s.get("url").getAsString();
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Details API error: " + e.getMessage());
        }
        return game;
    }
}
