package dev.questcore.integration;

import com.alessiodp.parties.api.Parties;
import com.alessiodp.parties.api.interfaces.PartiesAPI;
import com.alessiodp.parties.api.interfaces.Party;
import com.alessiodp.parties.api.interfaces.PartyPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PartiesHook {

    private static PartiesAPI api;

    public static void init() {
        if (Bukkit.getPluginManager().getPlugin("Parties") != null) {
            api = Parties.getApi();
        }
    }

    public static boolean isEnabled() {
        return api != null;
    }

    /**
     * Gets all online members of a player's party (including the player themselves).
     */
    public static List<Player> getOnlinePartyMembers(Player player) {
        List<Player> members = new ArrayList<>();
        if (!isEnabled()) {
            members.add(player);
            return members;
        }

        PartyPlayer partyPlayer = api.getPartyPlayer(player.getUniqueId());
        if (partyPlayer == null || !partyPlayer.isInParty()) {
            members.add(player);
            return members;
        }

        Party party = api.getParty(partyPlayer.getPartyName());
        if (party != null) {
            for (UUID memberUuid : party.getMembers()) {
                Player member = Bukkit.getPlayer(memberUuid);
                if (member != null && member.isOnline()) {
                    members.add(member);
                }
            }
        }
        return members;
    }
}
