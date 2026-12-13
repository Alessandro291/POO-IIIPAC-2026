package com.TioPablo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Tabla de las diez mejores partidas, guardada como texto plano. */
public final class ScoreBoard {
    private static final Path FILE = Path.of("puntuaciones.txt");
    public record Entry(String name, int score) { }
    private ScoreBoard() { }

    public static List<Entry> topTen() {
        List<Entry> entries = new ArrayList<>();
        if (Files.isRegularFile(FILE)) {
            try {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    int separator = line.lastIndexOf(';');
                    if (separator <= 0) continue;
                    try { entries.add(new Entry(line.substring(0, separator), Integer.parseInt(line.substring(separator + 1)))); }
                    catch (NumberFormatException ignored) { }
                }
            } catch (IOException ex) {
                System.err.println("No se pudo leer puntuaciones.txt: " + ex.getMessage());
            }
        }
        entries.sort(Comparator.comparingInt(Entry::score).reversed());
        return entries.stream().limit(10).toList();
    }

    public static void record(String name, int score) {
        List<Entry> entries = new ArrayList<>(topTen());
        String safeName = (name == null || name.isBlank() ? "Jugador" : name.strip()).replace(';', ',').replace('\n', ' ').replace('\r', ' ');
        entries.add(new Entry(safeName, score));
        entries.sort(Comparator.comparingInt(Entry::score).reversed());
        List<String> lines = entries.stream().limit(10).map(e -> e.name() + ";" + e.score()).toList();
        try { Files.write(FILE, lines, StandardCharsets.UTF_8); }
        catch (IOException ex) { System.err.println("No se pudo actualizar puntuaciones.txt: " + ex.getMessage()); }
    }
}
