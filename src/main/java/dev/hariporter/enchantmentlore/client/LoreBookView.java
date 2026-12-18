package dev.hariporter.enchantmentlore.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class LoreBookView extends BookViewScreen {
    private static final int MAX_ENTRIES=64, MAX_PAGES=128, MAX_STORY_CHARS=6000;

    private LoreBookView(List<Component> pages){super(new BookAccess(List.copyOf(pages)));}

    static LoreBookView from(Font font,ItemEnchantments data) {
        var pages=new ArrayList<Component>();
        if (data.isEmpty()) {
            pages.add(Component.translatable("enchantment_lore.reading.no_enchantments"));
            return new LoreBookView(pages);
        }
        var entries=data.keySet().stream().sorted(Comparator.comparing(LoreBookView::sortKey)).limit(MAX_ENTRIES).toList();
        boolean truncated=entries.size()<data.size();
        for(var holder:entries) {
            if (pages.size()>=MAX_PAGES-1) { truncated=true; break; }
            int level=data.getLevel(holder);
            List<FormattedText> rendered=new ArrayList<>();
            addLine(font,rendered,holder.value().description().copy().withStyle(ChatFormatting.BOLD));
            addLine(font,rendered,Component.translatable("enchantment_lore.reading.level",level));
            addLine(font,rendered,Component.translatable("enchantment_lore.reading.maximum",holder.value().getMaxLevel()));
            holder.value().definition().supportedItems().unwrapKey().ifPresent(group -> addLine(font,rendered,
                   Component.translatable("enchantment_lore.reading.supported","#"+group.location())));
            rendered.add(FormattedText.EMPTY);
            String key=holder.unwrapKey().map(k->"enchantment_lore."+k.location()+".lore").orElse("");
            if (!key.isEmpty()&&I18n.exists(key)) {
                addLine(font,rendered,Component.translatable("enchantment_lore.reading.lore").withStyle(ChatFormatting.BOLD));
                // Treat translation-pack content as text; never turn it into commands, links or item mutations.
                String story=I18n.get(key);
                int end=Math.min(story.length(),MAX_STORY_CHARS);
                if(end<story.length()&&end>0&&Character.isHighSurrogate(story.charAt(end-1)))end--;
                addLine(font,rendered,Component.literal(story.substring(0,end)+(end<story.length()?"…":"")));
            } else {
                addLine(font,rendered,Component.translatable("enchantment_lore.reading.no_lore").withStyle(ChatFormatting.ITALIC));
            }
            for (int start=0;start<rendered.size();) {
                if (pages.size()>=MAX_PAGES-1) {
                    truncated=true;
                    break;
                }
                int end=Math.min(start+Math.max(1,TEXT_HEIGHT/font.lineHeight), rendered.size());
                MutableComponent page=Component.empty();
                for (int row=start;row<end;row++) {
                    if (row>start) page.append("\n");
                    rendered.get(row).visit((style,text)->{
                        page.append(Component.literal(text).withStyle(style));
                        return java.util.Optional.empty();
                    },Style.EMPTY);
                }
                pages.add(page);
                start=end;
            }
        }
        if (truncated)pages.add(Component.translatable("enchantment_lore.reading.truncated"));
        return new LoreBookView(pages);
    }
    private static void addLine(Font font,List<FormattedText> rows,Component line){
        rows.addAll(font.getSplitter().splitLines(line,TEXT_WIDTH,Style.EMPTY));
    }
    private static String sortKey(Holder<Enchantment> item){
        return item.unwrapKey().map(k->k.location().toString()).orElseGet(()->item.value().description().getString());
    }
}

