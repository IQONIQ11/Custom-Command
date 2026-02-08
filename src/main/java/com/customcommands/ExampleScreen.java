package com.customcommands;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.*;

public class ExampleScreen extends Screen {
    private final List<EditBoxGroup> visibleRows = new ArrayList<>();
    private String currentFilter = "All";

    // Constants to ensure math is identical everywhere
    private final int boxAliasWidth = 70;
    private final int boxRealWidth = 110;
    private final int boxCatWidth = 70;
    private final int boxDelWidth = 50;
    private final int padding = 5;
    private final int totalRowWidth = boxAliasWidth + boxRealWidth + boxCatWidth + boxDelWidth + (padding * 3);

    public ExampleScreen() {
        super(Component.literal("Categorized Commands"));
    }

    @Override
    protected void init() {
        visibleRows.clear();
        int centerX = this.width / 2;
        int startX = centerX - (totalRowWidth / 2);

        Set<String> categories = new LinkedHashSet<>();
        categories.add("All");
        for (String[] data : CommandMapper.aliases.values()) {
            if (data.length >= 2 && !data[1].isEmpty()) categories.add(data[1]);
        }

        int tabX = 20;
        for (String cat : categories) {
            String label = cat.equals(currentFilter) ? "[" + cat + "]" : cat;
            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                saveStateToMemory();
                currentFilter = cat;
                this.rebuild();
            }).bounds(tabX, 40, 60, 20).build());
            tabX += 65;
        }

        int rowY = 85;
        for (Map.Entry<String, String[]> entry : CommandMapper.aliases.entrySet()) {
            if (currentFilter.equals("All") || currentFilter.equals(entry.getValue()[1])) {
                addRowToUI(entry.getKey(), entry.getValue()[0], entry.getValue()[1], rowY, startX);
                rowY += 25;
            }
        }

        // Bottom buttons centered relative to screen
        this.addRenderableWidget(Button.builder(Component.literal("+ Add New"), button -> {
            saveStateToMemory();
            String newCat = currentFilter.equals("All") ? "General" : currentFilter;
            CommandMapper.aliases.put("new_" + System.currentTimeMillis(), new String[]{"", newCat});
            this.rebuild();
        }).bounds(centerX - 105, this.height - 35, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> {
            saveStateToMemory();
            CommandMapper.save();
            this.onClose();
        }).bounds(centerX + 5, this.height - 35, 100, 20).build());
    }

    private void addRowToUI(String alias, String real, String cat, int rowY, int startX) {
        EditBox aliasBox = new EditBox(this.font, startX, rowY, boxAliasWidth, 20, Component.literal(""));
        if (!alias.startsWith("new_")) aliasBox.setValue(alias);
        aliasBox.setHint(Component.literal("hub").withStyle(ChatFormatting.DARK_GRAY));

        EditBox realBox = new EditBox(this.font, startX + boxAliasWidth + padding, rowY, boxRealWidth, 20, Component.literal(""));
        realBox.setValue(real);
        realBox.setHint(Component.literal("warp hub").withStyle(ChatFormatting.DARK_GRAY));

        EditBox catBox = new EditBox(this.font, startX + boxAliasWidth + boxRealWidth + (padding * 2), rowY, boxCatWidth, 20, Component.literal(""));
        catBox.setValue(cat);
        catBox.setHint(Component.literal("category name").withStyle(ChatFormatting.DARK_GRAY));

        Button delBtn = Button.builder(Component.literal("X").withStyle(ChatFormatting.RED), b -> {
            CommandMapper.aliases.remove(alias);
            this.rebuild();
        }).bounds(startX + boxAliasWidth + boxRealWidth + boxCatWidth + (padding * 3), rowY, boxDelWidth, 20).build();

        this.addRenderableWidget(aliasBox);
        this.addRenderableWidget(realBox);
        this.addRenderableWidget(catBox);
        this.addRenderableWidget(delBtn);
        visibleRows.add(new EditBoxGroup(aliasBox, realBox, catBox));
    }

    private void saveStateToMemory() {
        for (EditBoxGroup row : visibleRows) {
            String a = row.alias.getValue().trim();
            if (!a.isEmpty()) {
                CommandMapper.aliases.put(a, new String[]{row.real.getValue().trim(), row.cat.getValue().trim()});
            }
        }
    }

    private void rebuild() {
        this.clearWidgets();
        this.init();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int startX = centerX - (totalRowWidth / 2);

        guiGraphics.drawCenteredString(this.font, "Custom Command Manager", centerX, 15, 0xFFAA00);

        // Labels aligned exactly to the start of their boxes
        guiGraphics.drawString(this.font, "Alias", startX, 73, 0xFFFFFF);
        guiGraphics.drawString(this.font, "Command", startX + boxAliasWidth + padding, 73, 0xFFFFFF);
        guiGraphics.drawString(this.font, "Category", startX + boxAliasWidth + boxRealWidth + (padding * 2), 73, 0xFFFFFF);
    }

    private static class EditBoxGroup {
        public final EditBox alias, real, cat;
        public EditBoxGroup(EditBox a, EditBox r, EditBox c) { this.alias = a; this.real = r; this.cat = c; }
    }
}