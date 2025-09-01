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

    @Override
    public void onMessageReactionAdd(@NotNull MessageReactionAddEvent event) {
        User user = event.getUser();
        String emoji = event.getReaction().getEmoji().getAsReactionCode();
        Channel channel = event.getChannel();
        String channelMention = event.getChannel().getAsMention(); // IN this case, the mention will be a link to server channel
        event.getJumpUrl(); // Gets a jump link to the message with the reaction

        String message = user.getAsTag() + " reacted to a message with " + emoji + " in the " + channelMention + " channel";

        //event.getGuild().getDefaultChannel().asTextChannel().sendMessage(message).queue();
        event.getChannel().asTextChannel().sendMessage(message).queue();
    }

    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;

        String content = event.getMessage().getContentRaw();
        content = content.toLowerCase(Locale.ROOT);
        if (!content.contains("jarvis")) return;


        GenerateText jarvis = new GenerateText();
        String response = jarvis.getText(content);

        event.getChannel().sendMessage(response).queue();
    }


}
