//
// Decompiled by Procyon v0.6.0
//

package blockdelta.client.screen;

import java.net.URI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

public final class DisclaimerScreen extends Screen {
  private static final int CONTENT_PADDING = 20;
  private final blockdelta.client.screen.DisclaimerReadTimer disclaimerKeyState;
  private Button button;
  private static final int BUTTON_GAP = 6;
  private static final int BOTTOM_PADDING = 20;
  public static final String COMMUNITY_INVITE_URL = "https://qm.qq.com/q/qWSGh3Z40a";
  private static final int MIN_PANEL_WIDTH = 150;
  private List<FormattedCharSequence> footerLines;
  private boolean draggingScrollbar;
  private final boolean developmentPreview;
  private final Screen parentScreen;
  private List<FormattedCharSequence> disclaimerLines;
  private double scrollOffset;
  public static final String SUPPORT_INVITE_URL = "https://qm.qq.com/q/rdCLBGJfG2";

  protected void init() {
    super.init();
    final int n = this.panelWidth() - 40 - 6 - 8;
    final ArrayList list = new ArrayList();
    for (final String s : DisclaimerAcceptance.DISCLAIMER_PARAGRAPHS) {
      if ((s).isEmpty()) {
        ((List) list).add(FormattedCharSequence.EMPTY);
      } else {
        ((List) list).addAll((this.font).split((FormattedText) Component.literal(s), n));
      }
    }
    this.disclaimerLines = list;
    this.footerLines =
        (this.font)
            .split(
                (FormattedText) Component.literal("如果被骗，请通过下方交流群联系我们；未被骗也欢迎加入！"),
                this.panelWidth() - 40);
    this.scrollOffset = 0.0;
    this.draggingScrollbar = false;
    final int n2 = (this.panelWidth() - 40 - 8) / 2;
    this.addRenderableWidget(
        ((Button.builder(
                    (Component) Component.literal("交流群：799760325"),
                    ConfirmLinkScreen.confirmLink(
                        (Screen) this, URI.create("https://qm.qq.com/q/rdCLBGJfG2"))))
                .bounds(this.panelLeft() + 20, this.headingBottom(), n2, 20))
            .build());
    this.addRenderableWidget(
        ((Button.builder(
                    (Component) Component.literal("更新群：1009409024"),
                    ConfirmLinkScreen.confirmLink(
                        (Screen) this, URI.create("https://qm.qq.com/q/qWSGh3Z40a"))))
                .bounds(this.panelLeft() + 20 + n2 + 8, this.headingBottom(), n2, 20))
            .build());
    final int n3 = this.width / 2;
    final int n4 = this.panelTop() + this.panelHeight() - 34;
    if (this.developmentPreview) {
      this.addRenderableWidget(
          ((Button.builder((Component) Component.literal("返回"), (button -> this.onClose())))
                  .bounds(
                      n3 - Math.min(150, this.panelWidth() - 40) / 2,
                      n4,
                      Math.min(150, this.panelWidth() - 40),
                      20))
              .build());
      return;
    }
    final int min = Math.min(150, (this.panelWidth() - 40 - 12) / 2);
    this.button =
        ((Button.builder((Component) Component.literal("同意"), (button -> this.acceptAndContinue())))
                .bounds(n3 - min - 6, n4, min, 20))
            .build();
    (this.button).active = (this.disclaimerKeyState).mayAccept();
    this.addRenderableWidget(this.button);
    this.addRenderableWidget(
        ((Button.builder((Component) Component.literal("拒绝"), (button -> this.quitGame())))
                .bounds(n3 + 6, n4, min, 20))
            .build());
  }

  private void renderScrollbar(final GuiGraphicsExtractor guiGraphicsExtractor) {
    final int panelRight = this.panelRight();
    final int contentTop = this.contentTop();
    final int panelBottom = this.panelBottom();
    final int n = panelBottom - contentTop;
    (guiGraphicsExtractor).fill(panelRight, contentTop, panelRight + 6, panelBottom, 1073741824);
    final int maxScroll = this.maxScroll();
    if (maxScroll <= 0) {
      (guiGraphicsExtractor).fill(panelRight, contentTop, panelRight + 6, panelBottom, 820428915);
      return;
    }
    final int scrollbarThumbHeight = this.scrollbarThumbHeight(n);
    final int n2 =
        contentTop + (int) ((n - scrollbarThumbHeight) * (this.scrollOffset / maxScroll));
    (guiGraphicsExtractor)
        .fill(
            panelRight,
            n2,
            panelRight + 6,
            n2 + scrollbarThumbHeight,
            this.draggingScrollbar ? -7512 : -1654669);
  }

  private void scrollToMouseY(final double n) {
    final int contentTop = this.contentTop();
    final int n2 = this.panelBottom() - contentTop;
    final int maxScroll = this.maxScroll();
    if (n2 <= 0 || maxScroll <= 0) {
      return;
    }
    final int scrollbarThumbHeight = this.scrollbarThumbHeight(n2);
    this.scrollOffset =
        Math.max(
            0.0,
            Math.min(
                    (n - contentTop - scrollbarThumbHeight / 2.0)
                        / (double) Math.max(1, n2 - scrollbarThumbHeight),
                    1.0)
                * (double) maxScroll);
  }

  public DisclaimerScreen(final Screen parentScreen, final boolean b) {
    super((Component) Component.literal("Block Delta 免责声明与使用条款"));
    this.footerLines = List.of();
    this.disclaimerKeyState = new blockdelta.client.screen.DisclaimerReadTimer();
    this.disclaimerLines = List.of();
    this.parentScreen = parentScreen;
    this.developmentPreview = (b && (FabricLoader.getInstance()).isDevelopmentEnvironment());
  }

  private boolean isScrollbarHovered(final double n, final double n2) {
    final int panelRight = this.panelRight();
    return n >= panelRight - 6
        && n <= panelRight + 6 + 6
        && n2 >= this.contentTop() - 4
        && n2 <= this.panelBottom() + 4;
  }

  public void extractBackground(
      final GuiGraphicsExtractor guiGraphicsExtractor, final int n, final int n2, final float n3) {
    if (this.parentScreen != null) {
      (this.parentScreen).extractBackground(guiGraphicsExtractor, n, n2, n3);
    } else {
      super.extractBackground(guiGraphicsExtractor, n, n2, n3);
    }
  }

  public boolean mouseScrolled(final double n, final double n2, final double n3, final double n4) {
    this.scrollOffset =
        Math.max(0.0, Math.min(this.scrollOffset - n4 * 24.0, (double) this.maxScroll()));
    return true;
  }

  public boolean shouldCloseOnEsc() {
    return this.developmentPreview;
  }

  private void quitGame() {
    (Minecraft.getInstance()).stop();
  }

  public boolean mouseReleased(final MouseButtonEvent mouseButtonEvent) {
    if (this.draggingScrollbar) {
      this.draggingScrollbar = false;
      return true;
    }
    return super.mouseReleased(mouseButtonEvent);
  }

  private int contentTop() {
    return this.headingBottom() + 20 + 46;
  }

  private int panelWidth() {
    return Math.max(200, Math.min(this.width - 24, 900));
  }

  public void onClose() {
    if (this.developmentPreview) {
      (Minecraft.getInstance()).setScreenAndShow(this.parentScreen);
    }
  }

  private void updateScrollDragging(final int n, final int n2) {
    if (!((Minecraft.getInstance()).mouseHandler).isLeftPressed()) {
      this.draggingScrollbar = false;
      return;
    }
    if (!this.draggingScrollbar && this.maxScroll() > 0 && this.isScrollbarHovered(n, n2)) {
      this.draggingScrollbar = true;
    }
    if (this.draggingScrollbar) {
      this.scrollToMouseY(n2);
    }
  }

  private int textContentHeight() {
    final int size = (this.disclaimerLines).size();
    Objects.requireNonNull(this.font);
    return size * 11;
  }

  private int panelBottom() {
    return this.panelTop() + this.panelHeight() - 58;
  }

  private int panelLeft() {
    return (this.width - this.panelWidth()) / 2;
  }

  public boolean mouseDragged(
      final MouseButtonEvent mouseButtonEvent, final double n, final double n2) {
    if (this.draggingScrollbar) {
      this.scrollToMouseY((mouseButtonEvent).y());
      return true;
    }
    return super.mouseDragged(mouseButtonEvent, n, n2);
  }

  private int panelHeight() {
    return Math.max(200, Math.min(this.height - 24, 680));
  }

  public void tick() {
    super.tick();
    if (this.developmentPreview) {
      return;
    }
    this.scrollOffset = Math.max(0.0, Math.min(this.scrollOffset, (double) this.maxScroll()));
    if (this.maxScroll() <= 0) {
      (this.disclaimerKeyState).update(true, true, System.currentTimeMillis());
    } else {
      (this.disclaimerKeyState)
          .update(this.scrollOffset >= this.maxScroll() - 0.5, false, System.currentTimeMillis());
    }
    if (this.button != null) {
      (this.button).active = (this.disclaimerKeyState).mayAccept();
    }
  }

  private int maxScroll() {
    return Math.max(0, this.textContentHeight() - (this.panelBottom() - this.contentTop()));
  }

  private void renderContent(final GuiGraphicsExtractor guiGraphicsExtractor) {
    (guiGraphicsExtractor).fill(0, 0, this.width, this.height, -1476395008);
    final int panelLeft = this.panelLeft();
    final int panelTop = this.panelTop();
    final int panelWidth = this.panelWidth();
    (guiGraphicsExtractor)
        .fill(
            panelLeft, panelTop, panelLeft + panelWidth, panelTop + this.panelHeight(), -233565160);
    (guiGraphicsExtractor)
        .fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, -1654669);
    (guiGraphicsExtractor)
        .fill(panelLeft, panelTop + 2, panelLeft + panelWidth, panelTop + 3, -12963808);
    final MutableComponent withStyle =
        (Component.literal("免费模组，禁止倒卖！！！"))
            .withStyle((style -> ((Style) style).withBold(Boolean.TRUE)));
    ((guiGraphicsExtractor).pose()).pushMatrix();
    ((guiGraphicsExtractor).pose())
        .translate((float) panelLeft + panelWidth / 2.0f, (float) panelTop + 9.0f);
    ((guiGraphicsExtractor).pose()).scale(1.35f, 1.35f);
    (guiGraphicsExtractor)
        .text(
            this.font,
            (Component) withStyle,
            -(this.font).width(((Component) withStyle).getVisualOrderText()) / 2,
            0,
            -11205,
            false);
    ((guiGraphicsExtractor).pose()).popMatrix();
    int n = panelTop + 29;
    final Iterator<FormattedCharSequence> iterator = (this.footerLines).iterator();
    while ((iterator).hasNext()) {
      (guiGraphicsExtractor).text(this.font, (iterator).next(), panelLeft + 20, n, -43691);
      final int n2 = n;
      Objects.requireNonNull(this.font);
      n = n2 + 11;
    }
    final int n3 = this.headingBottom() + 20 + 8;
    (guiGraphicsExtractor).text(this.font, this.getTitle(), panelLeft + 20, n3, -7512);
    (guiGraphicsExtractor)
        .text(
            this.font,
            (Component) Component.literal("首次启动必须阅读并同意以下全部条款"),
            panelLeft + 20,
            n3 + 16,
            -6645094);
    (guiGraphicsExtractor)
        .fill(
            panelLeft + 20,
            this.contentTop() - 8,
            panelLeft + panelWidth - 20,
            this.contentTop() - 7,
            -11908534);
    final int n4 = panelLeft + panelWidth - 20 - 6 - 6;
    final int contentTop = this.contentTop();
    final int panelBottom = this.panelBottom();
    (guiGraphicsExtractor).enableScissor(panelLeft + 20, contentTop, n4, panelBottom);
    int n5 = contentTop - (int) this.scrollOffset;
    final Iterator<FormattedCharSequence> iterator2 = (this.disclaimerLines).iterator();
    while ((iterator2).hasNext()) {
      final FormattedCharSequence formattedCharSequence = (iterator2).next();
      final int n6 = n5;
      Objects.requireNonNull(this.font);
      if (n6 + 9 >= contentTop && n5 <= panelBottom) {
        (guiGraphicsExtractor).text(this.font, formattedCharSequence, panelLeft + 20, n5, -2697514);
      }
      final int n7 = n5;
      Objects.requireNonNull(this.font);
      n5 = n7 + 11;
    }
    (guiGraphicsExtractor).disableScissor();
    this.renderScrollbar(guiGraphicsExtractor);
    final int maxScroll = this.maxScroll();
    String s;
    int n8;
    if (this.developmentPreview) {
      s = "调试预览 · 返回不会改变同意记录";
      n8 = -1654669;
    } else if ((this.disclaimerKeyState).mayAccept()) {
      s = "已满足阅读要求，可点击“同意”继续";
      n8 = -6561141;
    } else if ((this.disclaimerKeyState).hasReachedEnd()) {
      s = "已到达末尾，请停留阅读 " + (this.disclaimerKeyState).remainingSeconds() + " 秒";
      n8 = -1654669;
    } else {
      s =
          "请阅读至条款末尾（"
              + ((maxScroll <= 0) ? 100 : ((int) (this.scrollOffset * 100.0 / maxScroll)))
              + "%）· 滚轮或拖动右侧滑块可滚动";
      n8 = -6645094;
    }
    (guiGraphicsExtractor)
        .text(this.font, (Component) Component.literal(s), panelLeft + 20, panelBottom + 6, n8);
  }

  public DisclaimerScreen(final Screen screen) {
    this(screen, false);
  }

  public void extractRenderState(
      final GuiGraphicsExtractor guiGraphicsExtractor, final int n, final int n2, final float n3) {
    this.updateScrollDragging(n, n2);
    if (this.parentScreen != null) {
      (this.parentScreen).extractRenderState(guiGraphicsExtractor, n, n2, n3);
    }
    (guiGraphicsExtractor).nextStratum();
    this.renderContent(guiGraphicsExtractor);
    super.extractRenderState(guiGraphicsExtractor, n, n2, n3);
  }

  private void acceptAndContinue() {
    if (!this.developmentPreview && (this.disclaimerKeyState).mayAccept()) {
      DisclaimerAcceptance.accept();
      (Minecraft.getInstance())
          .setScreenAndShow(((this.parentScreen == null) ? new TitleScreen() : this.parentScreen));
    }
  }

  private int panelRight() {
    return this.panelLeft() + this.panelWidth() - 20 - 6;
  }

  public boolean mouseClicked(final MouseButtonEvent mouseButtonEvent, final boolean b) {
    if (super.mouseClicked(mouseButtonEvent, b)) {
      return true;
    }
    if ((mouseButtonEvent).button() != 0
        || this.maxScroll() <= 0
        || !this.isScrollbarHovered((mouseButtonEvent).x(), (mouseButtonEvent).y())) {
      return false;
    }
    this.draggingScrollbar = true;
    this.scrollToMouseY((mouseButtonEvent).y());
    return true;
  }

  private int scrollbarThumbHeight(final int n) {
    final int textContentHeight = this.textContentHeight();
    if (textContentHeight <= 0) {
      return n;
    }
    return Math.max(28, n * n / textContentHeight);
  }

  private int panelTop() {
    return (this.height - this.panelHeight()) / 2;
  }

  private int headingBottom() {
    final int n = this.panelTop() + 35;
    final int size = (this.footerLines).size();
    Objects.requireNonNull(this.font);
    return n + size * 11;
  }
}
