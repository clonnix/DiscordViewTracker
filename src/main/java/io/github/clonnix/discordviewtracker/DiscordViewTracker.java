package io.github.clonnix.discordviewtracker;


import com.github.philippheuer.credentialmanager.CredentialManager;
import com.github.philippheuer.credentialmanager.CredentialManagerBuilder;
import com.github.philippheuer.credentialmanager.domain.OAuth2Credential;
import com.github.twitch4j.TwitchClient;
import com.github.twitch4j.TwitchClientBuilder;
import com.github.twitch4j.auth.TwitchAuth;
import io.github.cdimascio.dotenv.Dotenv;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.sharding.DefaultShardManagerBuilder;
import net.dv8tion.jda.api.sharding.ShardManager;

import javax.security.auth.login.LoginException;
import java.util.HashMap;
import java.util.Map;

public class DiscordViewTracker {

    private final Dotenv config;
    private final ShardManager shardManager;
    private final TwitchClient twitchClient;
    private OAuth2Credential twitchCredential;

    public DiscordViewTracker() throws LoginException {
//      --------TOKENS-------
        config = io.github.cdimascio.dotenv.Dotenv.configure().load();

        String discordToken = config.get("DISCORD_TOKEN");
        String clientID = config.get("TWITCH_CLIENT_ID");
        String clientSecret = config.get("TWITCH_CLIENT_SECRET");
        String accessToken = config.get("TWITCH_ACCESS_TOKEN");
        String refreshToken = config.get("TWITCH_REFRESH_TOKEN");
        String botUsername = config.get("TWITCH_BOT_USERNAME");
//      ---------DISCORD-----------
        DefaultShardManagerBuilder builder = DefaultShardManagerBuilder.createDefault(discordToken);
        builder.setStatus(OnlineStatus.DO_NOT_DISTURB);
        builder.setActivity(Activity.watching("Watching streamers"));
        shardManager = builder.build();
//      --------- TWITCH-----------
        Map<String, Object> twitchRefreshData = new HashMap<>();
        twitchRefreshData.put("refresh_token", refreshToken);
        OAuth2Credential credential = new OAuth2Credential("twitch", accessToken, twitchRefreshData);
        // -- credential manager -----
        CredentialManager credentialManager = CredentialManagerBuilder.builder().build();
        TwitchAuth.registerIdentityProvider(
                credentialManager,
                clientID,
                clientSecret,
                "http://localhost",
                false
        );
        credentialManager.addCredential("twitch", credential);

        this.twitchClient = TwitchClientBuilder.builder()
                .withCredentialManager(credentialManager)
                .withEnableChat(true)
                .build();

    }

    public Dotenv getConfig() {
        return config;
    }

    public static void main(String[] args) {
        try {
            DiscordViewTracker discordbot = new DiscordViewTracker();
        } catch (LoginException e) {
            System.out.println("Provided bot token is invalid");
        }

    }
}