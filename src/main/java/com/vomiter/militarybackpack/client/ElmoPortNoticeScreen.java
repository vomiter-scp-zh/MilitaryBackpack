package com.vomiter.militarybackpack.client;

import com.vomiter.militarybackpack.ClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ElmoPortNoticeScreen extends Screen {
    private static final int LINE_HEIGHT = 12;
    private final Screen parent;
    private MultiLineLabel message = MultiLineLabel.EMPTY;
    private int contentTop;
    private int messageHeight;
    private int scrollOffset;

    public ElmoPortNoticeScreen(Screen parent) {
        super(Component.translatable("militarybackpack.notice.elmo.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Component body = Component.translatable("militarybackpack.notice.elmo.detected")
                .append("\n\n")
                .append(Component.translatable("militarybackpack.notice.elmo.reason"))
                .append("\n\n")
                .append(Component.translatable("militarybackpack.notice.elmo.addon"));
        message = MultiLineLabel.create(font, body, Math.min(400, width - 40));
        messageHeight = Math.min(message.getLineCount() * LINE_HEIGHT, height - 100);
        scrollOffset = 0;
        int contentHeight = 28 + messageHeight + 38;
        contentTop = Math.max(16, (height - contentHeight) / 2);
        addRenderableWidget(Button.builder(
                        Component.translatable("militarybackpack.notice.elmo.acknowledge"),
                        button -> acknowledge())
                .bounds(width / 2 - 100, contentTop + contentHeight - 20, 200, 20)
                .build());
    }

    private void acknowledge() {
        ClientConfig.ELMO_PORT_NOTICE_ACKNOWLEDGED.set(true);
        ClientConfig.SPEC.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scrollOffset = Mth.clamp(scrollOffset - (int) (scrollY * LINE_HEIGHT * 3),
                0, Math.max(0, message.getLineCount() * LINE_HEIGHT - messageHeight));
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, contentTop, 0xFFFFFF);
        graphics.enableScissor(20, contentTop + 28, width - 20, contentTop + 28 + messageHeight);
        message.renderCentered(graphics, width / 2, contentTop + 28 - scrollOffset, LINE_HEIGHT, 0xFFFFFF);
        graphics.disableScissor();
    }

    @Override
    public Component getNarrationMessage() {
        return getTitle().copy().append(". ")
                .append(Component.translatable("militarybackpack.notice.elmo.detected"))
                .append(". ")
                .append(Component.translatable("militarybackpack.notice.elmo.reason"))
                .append(". ")
                .append(Component.translatable("militarybackpack.notice.elmo.addon"));
    }
}
