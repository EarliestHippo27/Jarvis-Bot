package xyz.johnytran.jarvis.gemini;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.jetbrains.annotations.NotNull;
import xyz.johnytran.jarvis.Main;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public class GenerateText {
    final Client client;
    final Connection conn;

    public GenerateText() {
        Properties prop = new Properties();
        String fileName = "config.properties";
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream(fileName)) {
            prop.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }

        String jdbcURL = prop.getProperty("db_url");
        String username = prop.getProperty("db_username");
        String password = prop.getProperty("db_password");

        client = new Client.Builder().apiKey(prop.getProperty("GEMINI_API_KEY")).build();

        try {
            conn = DriverManager.getConnection(jdbcURL, username, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    public String constructResponse(@NotNull MessageReceivedEvent event) {
        String response = "";
        String input = event.getMessage().getContentRaw();
        String user = event.getAuthor().getAsTag();

        String request = user + " asks, " + input;
        StringBuilder context = new StringBuilder("For context, this is a summary of them: [");
        context.append(getUserSummary(conn, user));
        context.append("]. ");
        context.append("These are the most recent conversations you've had: [");
        for (String conversation : getUserHistory(conn, user)) {
            context.append(conversation);
        }
        context.append("]. You may use info from the summary, but do not talk about it unless asked. ");

        response = getText(context + request);

        if(!response.isEmpty()) {
            if(!usernameExists(conn, user)) {
                createUserHistory(conn, user);
            }
            updateUserHistory(conn, user, request + ".\n You responded, " + response );

            String newSummary = getNewSummary(conn, user);
            if(!newSummary.isEmpty()) {
                updateUserSummary(conn, user, newSummary);
            }
        }

        return response;
    }

    public String getText(String req) {
        String res = "";
        String prompt = "Respond as if you were Jarvis from Iron Man in under 100 words unless asked to explain more: ";

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.0-flash-lite",
                        prompt + req,
                        null);

        res = response.text();

        return res;
    }

    public String getAnyResponse(String req) {
        String res = "";

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.0-flash-lite",
                        req,
                        null);

        res = response.text();

        return res;
    }

    public boolean usernameExists(Connection conn, String username) {
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                return res.next();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void createUserHistory(Connection conn, String username) {
        try (PreparedStatement query = conn.prepareStatement("insert into user_history (username, summary, history) values (?,?,?)")) {
            query.setString(1, username);
            query.setString(2, "Empty");
            Array history = conn.createArrayOf("text", new String[]{});
            query.setArray(3, history);

            query.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateUserSummary(Connection conn, String username, String newSummary) {
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    String update = "UPDATE user_history SET summary = ? WHERE username = ?";
                    PreparedStatement updateQuery = conn.prepareStatement(update);
                    updateQuery.setString(1, newSummary);
                    updateQuery.setString(2, username);

                    updateQuery.executeUpdate();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

    }

    public String getNewSummary(Connection conn, String username) {
        // Uses latest conversation
        String newSummary = "";
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    String currentSummary = res.getString("summary");
                    String[] history = (String[]) res.getArray("history").getArray();
                    String lastConversation = history[history.length-1];

                    newSummary = getAnyResponse(
                            "For user " + username + ", update this summary: ['" +
                                    currentSummary + "'] using your latest conversation with them: ['" +
                                    lastConversation +"']. It should be a summary of who they are, aliases " +
                                    "they go by, relationships with others and their interests" +
                                    "Keep your response under 200 words and ideally it should be concise bullet points."
                            );
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return newSummary;
    }

    public void updateUserHistory(Connection conn, String username, String conversation) {
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    String update = "UPDATE user_history SET history = array_append(history, ?) WHERE username = ?";
                    PreparedStatement updateQuery = conn.prepareStatement(update);
                    updateQuery.setString(1, conversation);
                    updateQuery.setString(2, username);
                    updateQuery.executeUpdate();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String[] getUserHistory(Connection conn, String username) {
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    return (String[]) res.getArray("history").getArray();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String[]{};
    }

    public String getUserSummary(Connection conn, String username) {
        try (PreparedStatement query = conn.prepareStatement("select * from user_history where username = ?")) {
            query.setString(1, username);
            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    return res.getString("summary");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new String();
    }
}
