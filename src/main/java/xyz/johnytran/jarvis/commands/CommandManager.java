package xyz.johnytran.jarvis.commands;

import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import org.jetbrains.annotations.NotNull;
import xyz.johnytran.jarvis.gemini.GenerateText;

import java.util.ArrayList;
import java.util.List;

public class CommandManager extends ListenerAdapter {
    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        String command = event.getName();

        if (command.equals("jarvis")) {
            String userTag = event.getUser().getAsTag();

            event.reply("****sybau**** saying my name").queue();
        }
    }

    // Server Commands


    @Override
    public void onGuildJoin(@NotNull GuildJoinEvent event) {
        List<CommandData> commandData = new ArrayList<CommandData>();

        commandData.add(Commands.slash("jarvis", "Ask Jarvis a Question"));
        event.getGuild().updateCommands().addCommands(commandData).queue();
    }

    @Override
    public void onGuildReady(@NotNull GuildReadyEvent event) {
        List<CommandData> commandData = new ArrayList<CommandData>();

        commandData.add(Commands.slash("jarvis", "Ask Jarvis a Question"));
        event.getGuild().updateCommands().addCommands(commandData).queue();
    }
}
