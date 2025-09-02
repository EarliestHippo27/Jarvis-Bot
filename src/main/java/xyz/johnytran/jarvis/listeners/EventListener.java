package xyz.johnytran.jarvis.listeners;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.Channel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import org.jetbrains.annotations.NotNull;
import xyz.johnytran.jarvis.gemini.GenerateText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventListener extends ListenerAdapter {
    final GenerateText jarvis;

    public EventListener(){
        jarvis = new GenerateText();
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String content = event.getMessage().getContentRaw();
        content = content.toLowerCase(Locale.ROOT);
        if (!content.contains("jarvis")) return;

        String response = jarvis.constructResponse(event);

        event.getChannel().sendMessage(response).queue();
    }


}
