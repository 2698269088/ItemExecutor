package top.mcocet.itemexecutor.action;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

/**
 * 音效动作：播放音效
 * 支持：Bukkit内置音效、自定义音效名称、全服播放、指定分类
 */
public class SoundAction implements Action {

    private final Sound sound;
    private final String soundName;         // 用于自定义音效名称
    private final float volume;
    private final float pitch;
    private final boolean global;           // 是否全服播放
    private final SoundCategory category;   // 音效分类
    private final boolean playAtLocation;   // 是否在玩家位置播放（而非仅玩家听到）

    public SoundAction(Sound sound) {
        this(sound, 1.0f, 1.0f, false, null, false);
    }

    public SoundAction(Sound sound, float volume, float pitch) {
        this(sound, volume, pitch, false, null, false);
    }

    public SoundAction(Sound sound, float volume, float pitch, boolean global) {
        this(sound, volume, pitch, global, null, false);
    }

    public SoundAction(Sound sound, float volume, float pitch, boolean global, SoundCategory category, boolean playAtLocation) {
        this.sound = sound;
        this.soundName = null;
        this.volume = volume;
        this.pitch = pitch;
        this.global = global;
        this.category = category;
        this.playAtLocation = playAtLocation;
    }

    public SoundAction(String soundName, float volume, float pitch) {
        this(soundName, volume, pitch, false, null, false);
    }

    public SoundAction(String soundName, float volume, float pitch, boolean global) {
        this(soundName, volume, pitch, global, null, false);
    }

    public SoundAction(String soundName, float volume, float pitch, boolean global, SoundCategory category, boolean playAtLocation) {
        this.sound = null;
        this.soundName = soundName;
        this.volume = volume;
        this.pitch = pitch;
        this.global = global;
        this.category = category;
        this.playAtLocation = playAtLocation;
    }

    @Override
    public void execute(Player player) {
        if (player == null) {
            return;
        }
        Location loc = player.getLocation();

        if (global) {
            // 全服播放 - 世界内所有玩家都能听到
            if (sound != null) {
                if (category != null) {
                    player.getWorld().playSound(loc, sound, category, volume, pitch);
                } else {
                    player.getWorld().playSound(loc, sound, volume, pitch);
                }
            } else if (soundName != null) {
                if (category != null) {
                    player.getWorld().playSound(loc, soundName, category, volume, pitch);
                } else {
                    player.getWorld().playSound(loc, soundName, volume, pitch);
                }
            }
        } else if (playAtLocation) {
            // 在位置播放 - 附近的玩家都能听到
            if (sound != null) {
                if (category != null) {
                    player.getWorld().playSound(loc, sound, category, volume, pitch);
                } else {
                    player.getWorld().playSound(loc, sound, volume, pitch);
                }
            } else if (soundName != null) {
                if (category != null) {
                    player.getWorld().playSound(loc, soundName, category, volume, pitch);
                } else {
                    player.getWorld().playSound(loc, soundName, volume, pitch);
                }
            }
        } else {
            // 仅触发玩家听到
            if (sound != null) {
                if (category != null) {
                    player.playSound(loc, sound, category, volume, pitch);
                } else {
                    player.playSound(loc, sound, volume, pitch);
                }
            } else if (soundName != null) {
                if (category != null) {
                    player.playSound(loc, soundName, category, volume, pitch);
                } else {
                    player.playSound(loc, soundName, volume, pitch);
                }
            }
        }
    }

    @Override
    public String getType() {
        return "SOUND";
    }
}
