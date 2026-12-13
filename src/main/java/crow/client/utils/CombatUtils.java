package crow.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;

public class CombatUtils {
    public static boolean canTarget(Entity entity, boolean idk) {
        if (entity != null && Minecraft.getMinecraft().thePlayer != null
                && entity != Minecraft.getMinecraft().thePlayer) {
            EntityLivingBase entityLivingBase = null;

            if (entity instanceof EntityLivingBase) {
                entityLivingBase = (EntityLivingBase) entity;
            }

            boolean isTeam = isTeam(Minecraft.getMinecraft().thePlayer, entity);
            boolean isVisible = (!entity.isInvisible());

            return !(entity instanceof EntityArmorStand) && isVisible
                    && (entity instanceof EntityPlayer && !isTeam && !idk || entity instanceof EntityAnimal
                            || entity instanceof EntityMob
                            || entity instanceof EntityLivingBase && entityLivingBase.isEntityAlive());
        } else {
            return false;
        }
    }

    private static String formattedName(Entity entity) {
        try {
            if (entity == null || entity.getDisplayName() == null) return "";
            String text = entity.getDisplayName().getFormattedText();
            return text == null ? "" : text;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean sameCharAt(String a, String b, int index) {
        return a.length() > index && b.length() > index && a.charAt(index) == b.charAt(index);
    }

    public static boolean isTeam(EntityPlayer player, Entity entity) {
        if (player != null && entity instanceof EntityPlayer
                && ((EntityPlayer) entity).getTeam() != null && player.getTeam() != null) {
            // Server display names can be short or uncolored during
            // login/tablist sync; never charAt() without a length check.
            String entityName = formattedName(entity);
            String playerName = formattedName(player);
            if (sameCharAt(entityName, playerName, 3) && sameCharAt(entityName, playerName, 2)) {
                return true;
            }
            return sameCharAt(entityName, playerName, 1) && sameCharAt(entityName, playerName, 0);
        } else {
            return true;
        }
    }

}
