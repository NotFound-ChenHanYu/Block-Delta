package blockdelta.client.screen;

import blockdelta.client.MinecraftClientAccess;
import blockdelta.client.ModKeyBindings;
import blockdelta.common.config.ConfigurationStore;
import blockdelta.common.config.EffectiveConfiguration;
import blockdelta.common.config.ModConfiguration;
import blockdelta.common.config.RenderQuality;
import blockdelta.common.medical.MedicalItemType;
import blockdelta.common.weapon.WeaponDefinition;
import blockdelta.common.weapon.WeaponRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.DoubleConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Configuration UI reconstructed from the original widget calls and callbacks. */
public final class ConfigurationScreen extends Screen {
  private static final int MAX_VISIBLE_ROWS = 4;
  private static final String[] TAB_NAMES = {"keys", "medical", "equip", "render", "gameplay"};
  private final Screen parentScreen;
  private final Set<EditBox> invalidInputs = new HashSet<>();
  private final List<PositionedText> labels = new ArrayList<>();
  private final KeyMapping[] keyBindings = {
    ModKeyBindings.INSPECT, ModKeyBindings.FINE_ANIMATIONS, ModKeyBindings.CRAWL
  };
  private ModConfiguration configuration = ConfigurationStore.currentConfiguration;
  private boolean configurationEditable;
  private boolean usingServerConfiguration;
  private int selectedTab;
  private int pageIndex;
  private KeyMapping keyBinding;
  private Button saveButton;
  private String statusTranslationKey = "";

  public ConfigurationScreen(Screen parentScreen) {
    super(Component.translatable("blockdelta.config.title"));
    this.parentScreen = parentScreen;
  }

  @Override
  protected void init() {
    configurationEditable = EffectiveConfiguration.canEditGameplaySettings();
    usingServerConfiguration = EffectiveConfiguration.canEditGlassBreaking();
    labels.clear();
    invalidInputs.clear();
    keyBinding = null;

    int contentWidth = Math.min(430, width - 24);
    int left = (width - contentWidth) / 2;
    int tabWidth = (contentWidth - 4 * (TAB_NAMES.length - 1)) / TAB_NAMES.length;
    for (int index = 0; index < TAB_NAMES.length; index++) {
      final int tab = index;
      Button tabButton =
          addButton(
              Component.translatable("blockdelta.config." + TAB_NAMES[index]),
              left + index * (tabWidth + 4),
              32,
              tabWidth,
              button -> {
                selectedTab = tab;
                pageIndex = 0;
                rebuildWidgets();
              });
      tabButton.active = selectedTab != index;
    }

    int rowsPerPage = Math.max(1, Math.min(MAX_VISIBLE_ROWS, (height - 134) / 28));
    int entryCount =
        switch (selectedTab) {
          case 0 -> keyBindings.length;
          case 1 -> MedicalItemType.values().length;
          case 2 -> WeaponRegistry.weapons.size();
          case 4 -> 1;
          default -> 3;
        };
    int pageCount = Math.max(1, (entryCount + rowsPerPage - 1) / rowsPerPage);
    pageIndex = Math.min(pageIndex, pageCount - 1);
    ModConfiguration visibleConfiguration =
        configurationEditable ? configuration : ConfigurationStore.defaultConfiguration;

    for (int row = 0; row < rowsPerPage; row++) {
      int entry = pageIndex * rowsPerPage + row;
      if (entry >= entryCount) {
        break;
      }
      int y = 80 + row * 28;
      switch (selectedTab) {
        case 0 -> addKeyBindingRow(keyBindings[entry], left, y, contentWidth);
        case 1 ->
            addMedicalRow(
                MedicalItemType.values()[entry], visibleConfiguration, left, y, contentWidth);
        case 2 ->
            addWeaponRow(
                WeaponRegistry.weapons.get(entry), visibleConfiguration, left, y, contentWidth);
        case 4 -> addGameplayRow(left, y, contentWidth);
        default -> addRenderRow(entry, left, y, contentWidth);
      }
    }

    Button previous =
        addButton(
            Component.literal("<"),
            width / 2 - 68,
            height - 54,
            24,
            button -> {
              pageIndex--;
              rebuildWidgets();
            });
    previous.active = pageIndex > 0;
    Button next =
        addButton(
            Component.literal(">"),
            width / 2 + 44,
            height - 54,
            24,
            button -> {
              pageIndex++;
              rebuildWidgets();
            });
    next.active = pageIndex < pageCount - 1;
    addLabel(
        Component.literal((pageIndex + 1) + " / " + pageCount), width / 2 - 26, height - 48, 52);

    int bottomButtonWidth = (contentWidth - 8) / 3;
    Button reset =
        addButton(
            Component.translatable("controls.reset"),
            left,
            height - 27,
            bottomButtonWidth,
            button -> resetKeyBindings());
    reset.active =
        selectedTab == 0
            || selectedTab == 3
            || (selectedTab == 4 ? usingServerConfiguration : configurationEditable);
    saveButton =
        addButton(
            Component.translatable("blockdelta.config.save"),
            left + bottomButtonWidth + 4,
            height - 27,
            bottomButtonWidth,
            button -> saveSettings());
    addButton(
        Component.translatable("gui.back"),
        left + (bottomButtonWidth + 4) * 2,
        height - 27,
        bottomButtonWidth,
        button -> onClose());
  }

  private void addKeyBindingRow(KeyMapping mapping, int left, int y, int contentWidth) {
    Component label = Component.translatable(mapping.getName());
    addLabel(label, left, y + 6, contentWidth - 198);
    Button keyButton =
        addButton(
            mapping.getTranslatedKeyMessage(),
            left + contentWidth - 192,
            y,
            98,
            button -> {
              keyBinding = mapping;
              button.setMessage(Component.translatable("blockdelta.config.waiting_key"));
            });
    keyButton.setTooltip(Tooltip.create(label));
    Button unbind =
        addButton(
            Component.literal("X"),
            left + contentWidth - 90,
            y,
            24,
            button -> setKeyBinding(mapping, InputConstants.UNKNOWN));
    unbind.setTooltip(Tooltip.create(Component.translatable("blockdelta.config.unbind")));
    addButton(
        Component.translatable("controls.reset"),
        left + contentWidth - 62,
        y,
        62,
        button -> setKeyBinding(mapping, mapping.getDefaultKey()));
  }

  private void addMedicalRow(
      MedicalItemType item,
      ModConfiguration visibleConfiguration,
      int left,
      int y,
      int contentWidth) {
    addLabel(
        Component.translatable("item.blockdelta." + item.itemId()),
        left,
        y + 6,
        contentWidth - 112);
    addNumericInput(
        visibleConfiguration.medicalPreparationTicks(item) / 20.0,
        60.0,
        left + contentWidth - 104,
        y,
        76,
        Component.translatable("blockdelta.config.preparation"),
        seconds ->
            configuration =
                configuration.withMedicalPreparationTicks(item, (int) Math.round(seconds * 20.0)));
    addLabel(
        Component.translatable("blockdelta.config.seconds"), left + contentWidth - 23, y + 6, 23);
  }

  private void addWeaponRow(
      WeaponDefinition weapon,
      ModConfiguration visibleConfiguration,
      int left,
      int y,
      int contentWidth) {
    boolean hasSpecialEquip = weapon.animationSettings().clips().containsKey("equip_special");
    blockdelta.common.config.EquipSelection selection =
        hasSpecialEquip
            ? visibleConfiguration.equipSelection(weapon)
            : new blockdelta.common.config.EquipSelection(
                blockdelta.common.config.EquipMode.NORMAL, 0.0);
    addLabel(
        Component.translatable("item.blockdelta." + weapon.itemIdentifier()),
        left,
        y + 6,
        contentWidth - 184);
    Button modeButton =
        addButton(
            inspectModeLabel(selection.mode()),
            left + contentWidth - 178,
            y,
            108,
            button -> {
              blockdelta.common.config.EquipSelection current =
                  configuration.equipSelection(weapon);
              configuration =
                  configuration.withEquipSelection(
                      weapon,
                      new blockdelta.common.config.EquipSelection(
                          current.mode().next(), current.specialProbability()));
              rebuildWidgets();
            });
    modeButton.active = configurationEditable && hasSpecialEquip;
    EditBox probability =
        addNumericInput(
            selection.specialProbability() * 100.0,
            100.0,
            left + contentWidth - 66,
            y,
            50,
            Component.translatable("blockdelta.config.special_probability"),
            percent ->
                configuration =
                    configuration.withEquipSelection(
                        weapon,
                        new blockdelta.common.config.EquipSelection(
                            configuration.equipSelection(weapon).mode(), percent / 100.0)));
    probability.setEditable(
        configurationEditable
            && hasSpecialEquip
            && selection.mode() == blockdelta.common.config.EquipMode.RANDOM);
    addLabel(Component.literal("%"), left + contentWidth - 12, y + 6, 12);
  }

  private void addRenderRow(int entry, int left, int y, int contentWidth) {
    if (entry == 0) {
      addRenderableWidget(
          CycleButton.builder(
                  (RenderQuality quality) ->
                      Component.translatable(
                          "blockdelta.config.quality." + quality.name().toLowerCase(Locale.ROOT)),
                  configuration.renderQuality())
              .withValues(RenderQuality.values())
              .create(
                  left,
                  y,
                  contentWidth,
                  20,
                  Component.translatable("blockdelta.config.render_quality"),
                  (button, quality) -> configuration = configuration.withRenderQuality(quality)));
      return;
    }
    boolean firstPerson = entry == 1;
    Component label =
        Component.translatable(
            firstPerson ? "blockdelta.config.first_person_scale" : "blockdelta.config.hand_scale");
    addLabel(label, left, y + 6, contentWidth - 112);
    double scale = firstPerson ? configuration.firstPersonScale() : configuration.handScale();
    EditBox input =
        addNumericInput(
            scale * 100.0,
            firstPerson ? 150.0 : 110.0,
            left + contentWidth - 104,
            y,
            76,
            label,
            percent ->
                configuration =
                    firstPerson
                        ? configuration.withFirstPersonScale(percent / 100.0)
                        : configuration.withHandScale(percent / 100.0));
    input.setEditable(true);
    addLabel(Component.literal("%"), left + contentWidth - 23, y + 6, 23);
  }

  private void addGameplayRow(int left, int y, int contentWidth) {
    Component label = Component.translatable("blockdelta.config.glass_breaking");
    if (usingServerConfiguration) {
      addRenderableWidget(
          CycleButton.onOffBuilder(configuration.glassBreaking())
              .create(
                  left,
                  y,
                  contentWidth,
                  20,
                  label,
                  (button, enabled) -> configuration = configuration.withGlassBreaking(enabled)));
    } else {
      addButton(label, left, y, contentWidth, button -> {}).active = false;
    }
  }

  private Component inspectModeLabel(blockdelta.common.config.EquipMode mode) {
    return Component.translatable("blockdelta.config.mode." + mode.name().toLowerCase(Locale.ROOT));
  }

  private Button addButton(Component label, int x, int y, int width, Button.OnPress action) {
    return addRenderableWidget(Button.builder(label, action).bounds(x, y, width, 20).build());
  }

  private void addLabel(Component text, int x, int y, int width) {
    labels.add(new PositionedText(text, x, y, Math.max(1, width)));
  }

  private EditBox addNumericInput(
      double value,
      double maximum,
      int x,
      int y,
      int width,
      Component label,
      DoubleConsumer update) {
    EditBox input = new EditBox(font, x, y, width, 20, label);
    input.setMaxLength(7);
    input.setValue(
        String.format(Locale.ROOT, "%.2f", value).replaceAll("0+$", "").replaceAll("\\.$", ""));
    input.setEditable(configurationEditable);
    input.setTooltip(Tooltip.create(label));
    input.setResponder(text -> {
      try {
        double parsed = Double.parseDouble(text);
        if (!Double.isFinite(parsed) || parsed < 0.0 || parsed > maximum) {
          throw new IllegalArgumentException();
        }
        update.accept(parsed);
        invalidInputs.remove(input);
        input.setTextColor(-2039584);
      } catch (IllegalArgumentException invalidValue) {
        invalidInputs.add(input);
        input.setTextColor(-34953);
      }
      if (saveButton != null) {
        saveButton.active = invalidInputs.isEmpty();
      }
    });
    return addRenderableWidget(input);
  }

  private void saveSettings() {
    if (!invalidInputs.isEmpty()) {
      return;
    }
    try {
      ConfigurationStore.applyConfiguration(
          configuration,
          EffectiveConfiguration.canEditGameplaySettings(),
          EffectiveConfiguration.canEditGlassBreaking());
      minecraft.options.save();
      onClose();
    } catch (IllegalStateException failure) {
      statusTranslationKey = "blockdelta.config.save_failed";
      System.getLogger("Block Delta")
          .log(System.Logger.Level.WARNING, "Failed to save Block Delta settings", failure);
    }
  }

  private void resetKeyBindings() {
    if (selectedTab == 0) {
      for (KeyMapping mapping : keyBindings) {
        mapping.setKey(mapping.getDefaultKey());
      }
      KeyMapping.resetMapping();
      minecraft.options.save();
    } else if (selectedTab == 3) {
      configuration = configuration.merge(ConfigurationStore.defaultConfiguration);
    } else if (selectedTab == 4) {
      if (usingServerConfiguration) {
        configuration =
            configuration.withGlassBreaking(
                ConfigurationStore.defaultConfiguration.glassBreaking());
      }
    } else if (configurationEditable) {
      ModConfiguration defaults = ConfigurationStore.defaultConfiguration;
      if (selectedTab == 1) {
        for (MedicalItemType item : MedicalItemType.values()) {
          configuration =
              configuration.withMedicalPreparationTicks(
                  item, defaults.medicalPreparationTicks(item));
        }
      } else {
        for (WeaponDefinition weapon : WeaponRegistry.weapons) {
          configuration = configuration.withEquipSelection(weapon, defaults.equipSelection(weapon));
        }
      }
    }
    rebuildWidgets();
  }

  private void setKeyBinding(KeyMapping mapping, InputConstants.Key key) {
    mapping.setKey(key);
    KeyMapping.resetMapping();
    minecraft.options.save();
    keyBinding = null;
    rebuildWidgets();
  }

  @Override
  public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
    if (keyBinding == null) {
      return super.mouseClicked(event, doubleClick);
    }
    setKeyBinding(keyBinding, InputConstants.Type.MOUSE.getOrCreate(event.button()));
    return true;
  }

  @Override
  public boolean keyPressed(KeyEvent event) {
    if (keyBinding == null) {
      return super.keyPressed(event);
    }
    setKeyBinding(
        keyBinding, event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
    return true;
  }

  @Override
  public void tick() {
    if (configurationEditable != EffectiveConfiguration.canEditGameplaySettings()
        || usingServerConfiguration != EffectiveConfiguration.canEditGlassBreaking()) {
      rebuildWidgets();
    }
  }

  @Override
  public void onClose() {
    MinecraftClientAccess.setScreen(parentScreen);
  }

  @Override
  public void extractRenderState(
      GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    graphics.centeredText(font, title, width / 2, 12, -1);
    String status =
        statusTranslationKey.isEmpty()
            ? (selectedTab == 3
                ? "blockdelta.config.local_render"
                : selectedTab == 4
                    ? (usingServerConfiguration
                        ? "blockdelta.config.local_server"
                        : "blockdelta.config.server_controlled")
                    : configurationEditable
                        ? "blockdelta.config.singleplayer"
                        : "blockdelta.config.multiplayer_locked")
            : statusTranslationKey;
    boolean warning =
        !statusTranslationKey.isEmpty()
            || (selectedTab == 4
                ? !usingServerConfiguration
                : !configurationEditable && selectedTab != 3);
    graphics.centeredText(
        font,
        font.plainSubstrByWidth(Component.translatable(status).getString(), width - 20),
        width / 2,
        60,
        warning ? -15254 : -4473925);
    for (PositionedText label : labels) {
      graphics.text(
          font,
          font.plainSubstrByWidth(label.text().getString(), label.width()),
          label.x(),
          label.y(),
          -1,
          false);
    }
    super.extractRenderState(graphics, mouseX, mouseY, partialTick);
  }
}
