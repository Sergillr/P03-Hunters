package com.example;

import static com.example.utils.ui.Ansi.BOLD;
import static com.example.utils.ui.Ansi.CYAN;
import static com.example.utils.ui.Ansi.MAGENTA;
import static com.example.utils.ui.Ansi.RED;
import static com.example.utils.ui.Ansi.RESET;
import static com.example.utils.ui.Ansi.WHITE;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import com.example.models.UnlockResult;
import com.example.services.AlphanumericHunter;
import com.example.services.DictionaryAttack;
import com.example.services.FinalBoss;
import com.example.services.PinBreaker;
import com.example.utils.input.Console;
import com.example.utils.input.Menu;
import com.example.utils.io.ProjectPaths;

/**
 * Menús de l'aplicació.
 */
public final class Menus {

    private static final String MAIN_TITLE = "HUNTERS - MENÚ PRINCIPAL";

    private static final List<String> MAIN_OPTIONS = List.of(
            "MISSIÓ 1 - PIN BREAKER",
            "MISSIÓ 2 - ALPHANUMERIC HUNTER",
            "MISSIÓ 3 - DICTIONARY ATTACK",
            "MISSIÓ 4 - FINAL BOSS",
            "ESTADÍSTIQUES",
            "SORTIR");

    private static final List<String> MAIN_DETAILS = List.of(
            "Seleccioni la missió que vol executar.");

    private static final Set<Integer> MAIN_GAPS_AFTER = Set.of(6);

    private static final String PIN_BREAKER_PDF = "data/01_caixa_forta.pdf";
    private static final String ALPHANUMERIC_PDF = "data/02_projecte_secret.pdf";
    private static final String DICTIONARY_PDF = "data/03_contrasenya_director.pdf";
    private static final String FINAL_BOSS_PDF = "data/04_arxiu_ultrasecret.pdf";
    private static final String DICTIONARY_FILE = "data/diccionari.txt";

    /** Opció del menú principal que tanca l'aplicació. */
    public static final int MAIN_EXIT_OPTION = 6;

    private static final int STATS_WIDTH = 90;

    private static UnlockResult pinBreakerResult;
    private static UnlockResult alphanumericHunterResult;
    private static UnlockResult dictionaryAttackResult;
    private static UnlockResult finalBossResult;

    private Menus() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Mostra el menú principal i retorna l'opció seleccionada.
     *
     * @return número de l'opció seleccionada, començant per {@code 1}
     */
    public static int mainMenu() {
        return Menu.getOption(MAIN_OPTIONS, MAIN_TITLE, MAIN_DETAILS, MAIN_GAPS_AFTER);
    }

    /**
     * Executa la missió 1: cerca el PIN de quatre dígits del PDF corresponent.
     */
    public static void runPinBreaker() {
        UnlockResult result = runMission("MISSIÓ 1 - PIN BREAKER", PIN_BREAKER_PDF, PinBreaker::breakPin);
        if (result != null) {
            pinBreakerResult = result;
        }
    }

    /**
     * Executa la missió 2: cerca la contrasenya alfanumèrica del PDF corresponent.
     */
    public static void runAlphanumericHunter() {
        UnlockResult result = runMission("MISSIÓ 2 - ALPHANUMERIC HUNTER", ALPHANUMERIC_PDF,
                AlphanumericHunter::breakAlphanumeric);
        if (result != null) {
            alphanumericHunterResult = result;
        }
    }

    /**
     * Executa la missió 3: prova les paraules del diccionari contra el PDF corresponent.
     */
    public static void runDictionaryAttack() {
        Path dictionary = ProjectPaths.resolve(DICTIONARY_FILE);
        UnlockResult result = runMission("MISSIÓ 3 - DICTIONARY ATTACK", DICTIONARY_PDF,
                path -> DictionaryAttack.breakDictionary(path, dictionary));
        if (result != null) {
            dictionaryAttackResult = result;
        }
    }

    /**
     * Executa la missió 4: combina cada paraula del diccionari amb inicial
     * majúscula i dos dígits finals.
     */
    public static void runFinalBoss() {
        Path dictionary = ProjectPaths.resolve(DICTIONARY_FILE);
        UnlockResult result = runMission("MISSIÓ 4 - FINAL BOSS", FINAL_BOSS_PDF,
                path -> FinalBoss.breakFinalBoss(path, dictionary));
        if (result != null) {
            finalBossResult = result;
        }
    }

    /**
     * Mostra les estadístiques de les missions executades durant la sessió.
     */
    public static void runStatistics() {
        Console.clean();
        showHeader("ESTADÍSTIQUES");

        printSection("RESULTATS PER MISSIÓ");
        printStatsHeader();
        printMissionStats("MISSIÓ 1 - PIN BREAKER", pinBreakerResult);
        printMissionStats("MISSIÓ 2 - ALPHANUMERIC HUNTER", alphanumericHunterResult);
        printMissionStats("MISSIÓ 3 - DICTIONARY ATTACK", dictionaryAttackResult);
        printMissionStats("MISSIÓ 4 - FINAL BOSS", finalBossResult);

        printSummary();

        Menu.pause();
    }

    private static void printStatsHeader() {
        System.out.printf("  %-32s %-14s %10s %12s %16s%n",
                "Missió", "Contrasenya", "Intents", "Temps", "Velocitat");
        System.out.println("  " + "-".repeat(STATS_WIDTH));
    }

    private static void printMissionStats(String mission, UnlockResult result) {
        if (result == null) {
            System.out.printf("  %-32s %-14s %10s %12s %16s%n",
                    mission, "-", "-", "-", "Pendent");
            return;
        }

        System.out.printf("  %-32s %-14s %,10d %9.3f s %9.0f int/s%n",
                mission, result.password(), result.attempts(),
                result.getTimeTakenSeconds(), attemptsPerSecond(result));
    }

    private static void printSummary() {
        UnlockResult[] results = { pinBreakerResult, alphanumericHunterResult,
                dictionaryAttackResult, finalBossResult };
        int completed = 0;
        int totalAttempts = 0;
        long totalMillis = 0;

        for (UnlockResult result : results) {
            if (result != null) {
                completed++;
                totalAttempts += result.attempts();
                totalMillis += result.timeTakenMillis();
            }
        }

        printSection("RESUM");

        if (completed == 0) {
            showInfo("Encara no s'ha executat cap missió.");
            return;
        }

        System.out.printf("  Missions completades: %d/%d%n", completed, results.length);
        System.out.printf("  Intents totals:       %,d%n", totalAttempts);
        System.out.printf("  Temps total:          %.3f s%n", totalMillis / 1000.0);
        System.out.printf("  Velocitat mitjana:    %,.0f intents/s%n",
                totalMillis > 0 ? totalAttempts / (totalMillis / 1000.0) : totalAttempts * 1000.0);
    }

    private static double attemptsPerSecond(UnlockResult result) {
        return result.timeTakenMillis() > 0
                ? result.getAttemptsPerSecond()
                : result.attempts() * 1000.0;
    }

    private static UnlockResult runMission(String title, String path, Function<String, UnlockResult> search) {
        Console.clean();
        showHeader(title);
        showInfo("Fitxer: %s%nCercant la contrasenya...", path);

        UnlockResult result = null;
        try {
            result = search.apply(path);
            printResult(result);
        } catch (RuntimeException exception) {
            String message = exception.getMessage();
            showError("%s", message == null ? exception.getClass().getSimpleName() : message);
        }

        Menu.pause();
        return result;
    }

    private static void printResult(UnlockResult result) {
        printSection("RESULTAT");
        System.out.printf("  Contrasenya trobada: %s%n", result.password());
        System.out.printf("  Intents realitzats:  %,d%n", result.attempts());
        System.out.printf("  Temps:               %.3f s%n", result.getTimeTakenSeconds());
        System.out.printf("  Velocitat:           %,.0f intents/s%n", result.getAttemptsPerSecond());
        System.out.println();
    }

    /**
     * Mostra una capçalera emmarcada amb el títol indicat.
     *
     * @param title títol de la capçalera
     */
    public static void showHeader(String title) {
        int innerWidth = Math.max(title.length() + 2, 52);
        String border = "+" + "=".repeat(innerWidth) + "+";
        String content = " " + title + " ".repeat(innerWidth - title.length() - 1);

        System.out.println();
        System.out.println(BOLD + CYAN + border + RESET);
        System.out.println(BOLD + CYAN + "|" + RESET + BOLD + WHITE + content + RESET + BOLD + CYAN + "|" + RESET);
        System.out.println(BOLD + CYAN + border + RESET);
        System.out.println();
    }

    /**
     * Mostra un missatge informatiu.
     *
     * @param message missatge o format
     * @param args    valors del format
     */
    public static void showInfo(String message, Object... args) {
        System.out.printf("%n%s %s%n", CYAN + BOLD + "[i]" + RESET, format(message, args));
    }

    /**
     * Mostra un missatge d'error.
     *
     * @param message missatge o format
     * @param args    valors del format
     */
    public static void showError(String message, Object... args) {
        System.out.printf("%n%s %s%n", RED + BOLD + "[ERR]" + RESET, format(message, args));
    }

    private static void printSection(String title) {
        System.out.printf("%n%s== %s ==%s%n%n", BOLD + MAGENTA, title, RESET);
    }

    private static String format(String message, Object... args) {
        return args.length == 0 ? message : String.format(message, args);
    }

    /**
     * Mostra un menú amb detalls i espais opcionals.
     *
     * @param options   opcions a mostrar
     * @param title     títol del menú
     * @param details   línies descriptives
     * @param gapsAfter opcions després de les quals es deixa una línia en blanc
     * @return número de l'opció seleccionada, començant per {@code 1}
     */
    public static int getOption(List<String> options, String title, List<String> details, Set<Integer> gapsAfter) {
        return Menu.getOption(options, title, details, gapsAfter);
    }

    /**
     * Mostra un menú amb detalls.
     *
     * @param options opcions a mostrar
     * @param title   títol del menú
     * @param details línies descriptives
     * @return número de l'opció seleccionada, començant per {@code 1}
     */
    public static int getOption(List<String> options, String title, List<String> details) {
        return Menu.getOption(options, title, details);
    }

    /**
     * Mostra un menú simple.
     *
     * @param options opcions a mostrar
     * @param title   títol del menú
     * @return número de l'opció seleccionada, començant per {@code 1}
     */
    public static int getOption(List<String> options, String title) {
        return Menu.getOption(options, title);
    }
}
