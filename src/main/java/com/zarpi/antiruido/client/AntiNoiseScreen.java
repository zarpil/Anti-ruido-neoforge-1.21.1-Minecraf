package com.zarpi.antiruido.client;

import com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity;
import com.zarpi.antiruido.menu.AntiNoiseMenu;
import com.zarpi.antiruido.network.UpdateAntiNoisePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

// Interfaz gráfica (GUI) del Bloque Antiruido que renderiza el panel tipo contenedor de Minecraft
public class AntiNoiseScreen extends AbstractContainerScreen<AntiNoiseMenu> {

    // --- Estado de la Interfaz ---
    private final List<String> localSounds = new ArrayList<>();
    private int localRadius = 16;

    // Catálogo completo de sonidos registrados en el juego
    private final List<String> allRegistrySounds = new ArrayList<>();
    private final List<String> allModNamespaces = new ArrayList<>();

    // Variables de Filtros
    private int modFilterIndex = 0;
    private int categoryFilterIndex = 0;
    private static final String[] CATEGORIES = {
        "All", "block", "entity", "ambient", "item", "ui", "weather", "music", "enchant", "event"
    };

    // Widgets interactivos
    private EditBox searchBox;

    // Control de Páginas
    private int muffledPage = 0;
    private int registryPage = 0;
    private static final int ITEMS_PER_PAGE = 8;
    private static final int REGISTRY_PER_PAGE = 6;

    // Constantes de Diseño y Maquetación
    private static final int GUI_W = 420;
    private static final int GUI_H = 220;
    private static final int COL_W = 130;  // Ancho de las 3 columnas
    private static final int ROW_H = 20;   // Alto de las filas de sonidos

    public AntiNoiseScreen(AntiNoiseMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_W;
        this.imageHeight = GUI_H;
        this.inventoryLabelY = Integer.MAX_VALUE; // Ocultamos el texto por defecto de "Inventario"
        this.titleLabelY = Integer.MAX_VALUE;     // Ocultamos el título estándar
    }

    @Override
    protected void init() {
        super.init();

        // Recuperamos la información guardada en el BlockEntity correspondiente
        BlockEntity be = this.minecraft.level.getBlockEntity(this.menu.getBlockPos());
        if (be instanceof AntiNoiseBlockEntity antiNoiseBE) {
            this.localSounds.clear();
            this.localSounds.addAll(antiNoiseBE.getMuffledSounds());
            this.localRadius = antiNoiseBE.getGlobalRadius();
        }

        // Construimos la lista completa de sonidos registrados del registro global
        if (this.allRegistrySounds.isEmpty()) {
            for (var rl : net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.keySet()) {
                String soundId = rl.toString();
                if (soundId.startsWith("minecraft:music") || soundId.startsWith("minecraft:ui")) {
                    continue;
                }
                this.allRegistrySounds.add(soundId);
            }
            this.allRegistrySounds.sort(String::compareTo);

            // Obtenemos todos los namespaces de los mods cargados para los filtros
            this.allModNamespaces.add("All");
            for (String sound : this.allRegistrySounds) {
                String ns = sound.split(":")[0];
                if (!this.allModNamespaces.contains(ns)) {
                    this.allModNamespaces.add(ns);
                }
            }
        }

        // Caja de texto del buscador
        String prevSearch = this.searchBox != null ? this.searchBox.getValue() : "";
        this.searchBox = new EditBox(this.font, this.leftPos + 282, this.topPos + 38, 126, 12, Component.literal(""));
        this.searchBox.setMaxLength(80);
        this.searchBox.setHint(Component.translatable("gui.antiruido.search"));
        this.searchBox.setValue(prevSearch);
        this.searchBox.setResponder(val -> {
            this.registryPage = 0;
        });
        this.addRenderableWidget(this.searchBox);

        rebuildWidgets();
    }

    // Instancia y posiciona los botones del panel
    protected void rebuildWidgets() {
        this.clearWidgets();
        
        if (this.searchBox != null) {
            this.addRenderableWidget(this.searchBox);
        }

        int x = this.leftPos;
        int y = this.topPos;

        // ── Ajustes del radio global (esquina superior / barra superior) ──
        int radY = y + 5;
        int radCenterX = x + GUI_W / 2;

        addRenderableWidget(Button.builder(Component.literal("-10"), b -> {
            localRadius = Math.max(1, localRadius - 10); sendUpdate();
        }).bounds(radCenterX - 95, radY, 26, 14).build());

        addRenderableWidget(Button.builder(Component.literal("-1"), b -> {
            localRadius = Math.max(1, localRadius - 1); sendUpdate();
        }).bounds(radCenterX - 66, radY, 20, 14).build());

        addRenderableWidget(Button.builder(Component.literal("+1"), b -> {
            localRadius = Math.min(64, localRadius + 1); sendUpdate();
        }).bounds(radCenterX + 46, radY, 20, 14).build());

        addRenderableWidget(Button.builder(Component.literal("+10"), b -> {
            localRadius = Math.min(64, localRadius + 10); sendUpdate();
        }).bounds(radCenterX + 69, radY, 26, 14).build());

        // ── Control de páginas de silenciados (Columna 1) ──
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (muffledPage > 0) {
                muffledPage--;
                rebuildWidgets();
            }
        }).bounds(x + 15, y + 199, 20, 14).build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            int maxMuffledPages = (int) Math.ceil((double) localSounds.size() / ITEMS_PER_PAGE);
            if (muffledPage < maxMuffledPages - 1) {
                muffledPage++;
                rebuildWidgets();
            }
        }).bounds(x + 115, y + 199, 20, 14).build());

        // ── Botones de filtros del catálogo (Columna 3) ──
        String currentMod = allModNamespaces.isEmpty() ? "All" : allModNamespaces.get(modFilterIndex);
        String modLabel = "Mod: " + (currentMod.length() > 6 ? currentMod.substring(0, 5) + "." : currentMod);
        addRenderableWidget(Button.builder(Component.literal(modLabel), b -> {
            modFilterIndex = (modFilterIndex + 1) % allModNamespaces.size();
            registryPage = 0;
            rebuildWidgets();
        }).bounds(x + 280, y + 55, 64, 14).build());

        String currentCat = CATEGORIES[categoryFilterIndex];
        addRenderableWidget(Button.builder(Component.literal("Cat: " + currentCat), b -> {
            categoryFilterIndex = (categoryFilterIndex + 1) % CATEGORIES.length;
            registryPage = 0;
            rebuildWidgets();
        }).bounds(x + 346, y + 55, 64, 14).build());

        // ── Control de páginas del catálogo completo (Columna 3) ──
        addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (registryPage > 0) {
                registryPage--;
                rebuildWidgets();
            }
        }).bounds(x + 285, y + 195, 25, 14).build());

        addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            List<String> filtered = getFilteredRegistrySounds();
            int maxRegistryPages = (int) Math.ceil((double) filtered.size() / REGISTRY_PER_PAGE);
            if (registryPage < maxRegistryPages - 1) {
                registryPage++;
                rebuildWidgets();
            }
        }).bounds(x + 380, y + 195, 25, 14).build());
    }

    // Bloqueamos que la tecla del inventario (E) o similares cierren el menú si se está escribiendo en el buscador
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchBox != null && searchBox.isFocused()) {
            if (keyCode == 256) {
                searchBox.setFocused(false);
                return true;
            }
            return searchBox.keyPressed(keyCode, scanCode, modifiers) || true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (searchBox != null && searchBox.isFocused()) {
            return searchBox.charTyped(codePoint, modifiers);
        }
        return super.charTyped(codePoint, modifiers);
    }

    // Gestionamos las coordenadas y filas cuando se hace clic en alguna de las 3 columnas
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = this.leftPos;
        int y = this.topPos;

        // Clic en Columna 1 (Sonidos Silenciados) - Remueve de la lista
        if (mouseX >= x + 10 && mouseX < x + 140 && mouseY >= y + 36 && mouseY < y + 196) {
            int clickedRow = (int) ((mouseY - (y + 36)) / ROW_H);
            if (clickedRow >= 0 && clickedRow < ITEMS_PER_PAGE) {
                int index = muffledPage * ITEMS_PER_PAGE + clickedRow;
                if (index >= 0 && index < localSounds.size()) {
                    localSounds.remove(index);
                    sendUpdate();
                    rebuildWidgets();
                    return true;
                }
            }
        }

        // Clic en Columna 2 (Sonidos Recientes) - Añade a la lista de silenciados
        if (mouseX >= x + 145 && mouseX < x + 275 && mouseY >= y + 36 && mouseY < y + 196) {
            int clickedRow = (int) ((mouseY - (y + 36)) / ROW_H);
            List<String> recents = getFilteredRecentSounds();
            if (clickedRow >= 0 && clickedRow < Math.min(recents.size(), ITEMS_PER_PAGE)) {
                String soundId = recents.get(clickedRow);
                if (!localSounds.contains(soundId)) {
                    localSounds.add(soundId);
                    sendUpdate();
                    rebuildWidgets();
                }
                return true;
            }
        }

        // Clic en Columna 3 (Catálogo general) - Añade a la lista de silenciados
        if (mouseX >= x + 280 && mouseX < x + 410 && mouseY >= y + 72 && mouseY < y + 192) {
            int clickedRow = (int) ((mouseY - (y + 72)) / ROW_H);
            if (clickedRow >= 0 && clickedRow < REGISTRY_PER_PAGE) {
                List<String> filtered = getFilteredRegistrySounds();
                int index = registryPage * REGISTRY_PER_PAGE + clickedRow;
                if (index >= 0 && index < filtered.size()) {
                    String soundId = filtered.get(index);
                    if (!localSounds.contains(soundId)) {
                        localSounds.add(soundId);
                        sendUpdate();
                        rebuildWidgets();
                    }
                    return true;
                }
            }
        }

        // Si no hicimos clic en ninguna columna, dejamos que interactúe con los botones y widgets comunes
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // Renderiza el fondo estilo panel gris clásico con relieve 3D e insets oscuros
    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x1 = this.leftPos;
        int y1 = this.topPos;
        int x2 = x1 + this.imageWidth;
        int y2 = y1 + this.imageHeight;

        // Fondo gris claro exterior con bordes 3D
        g.fill(x1, y1, x2, y2, 0xFFC6C6C6);
        g.fill(x1, y1, x2, y1 + 2, 0xFFFFFFFF);
        g.fill(x1, y1, x1 + 2, y2, 0xFFFFFFFF);
        g.fill(x1, y2 - 2, x2, y2, 0xFF555555);
        g.fill(x2 - 2, y1, x2, y2, 0xFF555555);

        // Paneles oscuros hundidos matched con el área de clic
        drawSunkenPanel(g, x1 + 10, y1 + 36, x1 + 140, y1 + 196);
        drawSunkenPanel(g, x1 + 145, y1 + 36, x1 + 275, y1 + 196);
        drawSunkenPanel(g, x1 + 280, y1 + 72, x1 + 410, y1 + 192);
    }

    private void drawSunkenPanel(GuiGraphics g, int px1, int py1, int px2, int py2) {
        g.fill(px1, py1, px2, py2, 0xFF2B2B2B);
        g.fill(px1, py1, px2, py1 + 1, 0xFF000000);
        g.fill(px1, py1, px1 + 1, py2, 0xFF000000);
        g.fill(px1, py2 - 1, px2, py2, 0xFFFFFFFF);
        g.fill(px2 - 1, py1, px2, py2, 0xFFFFFFFF);
    }

    // Renderizado de las etiquetas de texto, tooltips e indicadores
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);
        super.render(g, mouseX, mouseY, partialTick);
        this.renderTooltip(g, mouseX, mouseY);

        int x = this.leftPos;
        int y = this.topPos;

        // Cabeceras principales
        g.drawString(this.font, Component.translatable("block.antiruido.anti_noise_block"), x + 10, y + 15, 0xFF404040, false);
        g.drawString(this.font, Component.translatable("gui.antiruido.muffled_sounds"), x + 12, y + 23, 0xFF404040, false);
        g.drawString(this.font, Component.translatable("gui.antiruido.recent_sounds"), x + 147, y + 23, 0xFF404040, false);
        g.drawString(this.font, Component.translatable("gui.antiruido.all_sounds"), x + 282, y + 23, 0xFF404040, false);

        String radiusText = "§8Radio: §0" + localRadius + "m";
        g.drawCenteredString(this.font, radiusText, x + GUI_W / 2, y + 8, 0xFF3F3F3F);

        // Ayudas de interacción inferiores
        g.drawString(this.font, Component.translatable("gui.antiruido.click_to_remove"), x + 12, y + 199, 0xFF707070, false);
        g.drawString(this.font, Component.translatable("gui.antiruido.click_to_add"), x + 147, y + 199, 0xFF707070, false);

        // Renders de los nombres de sonidos de la Columna 1
        int startMuffled = muffledPage * ITEMS_PER_PAGE;
        int endMuffled = Math.min(startMuffled + ITEMS_PER_PAGE, localSounds.size());
        for (int i = startMuffled; i < endMuffled; i++) {
            int row = i - startMuffled;
            String sound = localSounds.get(i);
            String display = formatSoundName(sound);
            
            int yPos = y + 36 + row * ROW_H;
            g.drawString(this.font, display, x + 14, yPos + 6, 0xFFE0E0E0, false);
            
            if (mouseX >= x + 10 && mouseX <= x + 140 && mouseY >= yPos && mouseY < yPos + ROW_H) {
                g.fill(x + 11, yPos + 1, x + 139, yPos + ROW_H - 1, 0x30FFFFFF);
                g.renderTooltip(this.font, Component.literal(sound), mouseX, mouseY);
            }
        }

        // Renders de los nombres de sonidos de la Columna 2
        List<String> recents = getFilteredRecentSounds();
        for (int i = 0; i < Math.min(recents.size(), ITEMS_PER_PAGE); i++) {
            String sound = recents.get(i);
            String display = formatSoundName(sound);
            
            int yPos = y + 36 + i * ROW_H;
            int color = 0xFFE0E0E0;
            g.drawString(this.font, display, x + 149, yPos + 6, color, false);
            
            if (mouseX >= x + 145 && mouseX <= x + 275 && mouseY >= yPos && mouseY < yPos + ROW_H) {
                g.fill(x + 146, yPos + 1, x + 274, yPos + ROW_H - 1, 0x30FFFFFF);
                g.renderTooltip(this.font, Component.literal(sound), mouseX, mouseY);
            }
        }

        // Renders de los nombres de sonidos de la Columna 3
        List<String> filtered = getFilteredRegistrySounds();
        int startRegistry = registryPage * REGISTRY_PER_PAGE;
        int endRegistry = Math.min(startRegistry + REGISTRY_PER_PAGE, filtered.size());
        for (int i = startRegistry; i < endRegistry; i++) {
            int row = i - startRegistry;
            String sound = filtered.get(i);
            String display = formatSoundName(sound);
            
            int yPos = y + 72 + row * ROW_H;
            int color = localSounds.contains(sound) ? 0xFF7F7F7F : 0xFFE0E0E0;
            g.drawString(this.font, display, x + 284, yPos + 6, color, false);
            
            if (mouseX >= x + 280 && mouseX <= x + 410 && mouseY >= yPos && mouseY < yPos + ROW_H) {
                g.fill(x + 281, yPos + 1, x + 409, yPos + ROW_H - 1, 0x30FFFFFF);
                g.renderTooltip(this.font, Component.literal(sound), mouseX, mouseY);
            }
        }

        // Contador de sonidos mostrados en el catálogo
        String countText = filtered.size() + " " + Component.translatable("gui.antiruido.sounds").getString();
        g.drawString(this.font, countText, x + 282, y + 199, 0xFF707070, false);

        // Indicadores visuales de páginas
        int maxMuffledPages = (int) Math.ceil((double) localSounds.size() / ITEMS_PER_PAGE);
        if (maxMuffledPages > 1) {
            String pageText = (muffledPage + 1) + "/" + maxMuffledPages;
            g.drawCenteredString(this.font, pageText, x + 75, y + 202, 0xFF404040);
        }

        int maxRegistryPages = (int) Math.ceil((double) filtered.size() / REGISTRY_PER_PAGE);
        if (maxRegistryPages > 1) {
            String pageText = (registryPage + 1) + "/" + maxRegistryPages;
            g.drawCenteredString(this.font, pageText, x + 338, y + 198, 0xFF404040);
        }
    }

    // Aplica las exclusiones y filtros de búsqueda al catálogo completo
    private List<String> getFilteredRegistrySounds() {
        String query = this.searchBox != null ? this.searchBox.getValue().trim().toLowerCase() : "";
        String modFilter = allModNamespaces.isEmpty() ? "All" : allModNamespaces.get(modFilterIndex);
        String catFilter = CATEGORIES[categoryFilterIndex];

        List<String> filtered = new ArrayList<>();
        for (String sound : allRegistrySounds) {
            String mod = sound.split(":")[0];
            String path = sound.contains(":") ? sound.split(":")[1] : sound;

            if (!modFilter.equalsIgnoreCase("All") && !mod.equalsIgnoreCase(modFilter)) {
                continue;
            }

            if (!catFilter.equalsIgnoreCase("All")) {
                if (!path.startsWith(catFilter + ".")) {
                    continue;
                }
            }

            if (!query.isEmpty() && !sound.toLowerCase().contains(query)) {
                continue;
            }

            filtered.add(sound);
        }
        return filtered;
    }

    // Filtra la lista de sonidos recientes para excluir los que ya están silenciados
    private List<String> getFilteredRecentSounds() {
        List<String> rawRecents = SoundInterceptor.getRecentSounds();
        List<String> filtered = new ArrayList<>();
        for (String sound : rawRecents) {
            if (!localSounds.contains(sound)) {
                filtered.add(sound);
            }
        }
        return filtered;
    }

    // Despacha los cambios confirmados al servidor
    private void sendUpdate() {
        if (this.minecraft != null && this.minecraft.getConnection() != null) {
            this.minecraft.getConnection().send(new UpdateAntiNoisePayload(this.menu.getBlockPos(), this.localRadius, new ArrayList<>(this.localSounds)));
        }
    }

    // Recorta nombres largos para que no salgan de la maquetación
    private String formatSoundName(String soundId) {
        String name = soundId;
        if (name.contains(":")) {
            name = name.substring(name.indexOf(":") + 1);
        }
        if (name.length() > 18) {
            name = name.substring(0, 16) + "..";
        }
        return name;
    }
}
