package xyz.johnytran.jarvis;

import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.sharding.DefaultShardManagerBuilder;
import net.dv8tion.jda.api.sharding.ShardManager;
import xyz.johnytran.jarvis.commands.CommandManager;
import xyz.johnytran.jarvis.listeners.EventListener;

import javax.security.auth.login.LoginException;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Main {
    private final ShardManager shardManager;

    public Main() throws LoginException {
        Properties prop = new Properties();
        String fileName = "config.properties";
        try (InputStream input = Main.class.getClassLoader().getResourceAsStream(fileName)) {
            prop.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }

        DefaultShardManagerBuilder builder = DefaultShardManagerBuilder.createDefault(prop.getProperty("token"));
        builder.setStatus(OnlineStatus.ONLINE);
        builder.setActivity(Activity.competing("AI Standoff"));
        builder.enableIntents(GatewayIntent.MESSAGE_CONTENT);
        shardManager = builder.build();

        shardManager.addEventListener(new EventListener());
        shardManager.addEventListener(new CommandManager());
    }

    public ShardManager getShardManager() {
        return shardManager;
    }

    public static void main(String[] args) {

        try {
            Main bot = new Main();
        } catch (LoginException e) {
            System.out.println("Invalid Token");
        }


    }
}