package net.globalpeace;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public final class GlobalPeaceConfigScreen extends Screen {
	private final @Nullable Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

	public GlobalPeaceConfigScreen(@Nullable Screen parent) {
		super(Component.translatable("globalpeace.config.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		GlobalPeaceConfig config = GlobalPeaceConfig.get();
		String tag = "[" + config.globalTag + "]";

		layout.addTitleHeader(title, font);

		LinearLayout content = layout.addToContents(LinearLayout.vertical().spacing(10));
		content.defaultCellSetting().alignHorizontallyCenter();

		content.addChild(hideToggle(
				Component.translatable("globalpeace.config.global_chat", tag),
				"globalpeace.config.state.hidden", "globalpeace.config.state.shown",
				config.hideGlobalChat,
				hide -> config.hideGlobalChat = hide));

		content.addChild(hideToggle(
				Component.translatable("globalpeace.config.join_leave"),
				"globalpeace.config.state.hidden_plural", "globalpeace.config.state.shown_plural",
				config.hideJoinLeave,
				hide -> config.hideJoinLeave = hide));

		content.addChild(new MultiLineTextWidget(
				Component.translatable("globalpeace.config.description", tag), font)
				.setMaxWidth(280)
				.setCentered(true));

		content.addChild(new MultiLineTextWidget(
				Component.translatable("globalpeace.config.hidden_count", ChatFilter.hiddenThisSession()), font)
				.setCentered(true));

		layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());

		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	private static CycleButton<Boolean> hideToggle(Component label, String hiddenKey, String shownKey,
			boolean hidden, Consumer<Boolean> setter) {
		return CycleButton
				.booleanBuilder(Component.translatable(hiddenKey), Component.translatable(shownKey), hidden)
				.create(0, 0, 240, Button.DEFAULT_HEIGHT, label, (button, hide) -> {
					setter.accept(hide);
					GlobalPeaceConfig.save();
				});
	}

	@Override
	protected void repositionElements() {
		layout.arrangeElements();
	}

	@Override
	public void onClose() {
		GlobalPeaceConfig.save();
		minecraft.gui.setScreen(parent);
	}
}
