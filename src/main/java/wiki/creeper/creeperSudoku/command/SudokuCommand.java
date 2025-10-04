package wiki.creeper.creeperSudoku.command;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import wiki.creeper.creeperSudoku.CreeperSudoku;
import wiki.creeper.creeperSudoku.config.MessageService;
import wiki.creeper.creeperSudoku.domain.board.BoardState;
import wiki.creeper.creeperSudoku.domain.generator.DailyPuzzleService;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator;
import wiki.creeper.creeperSudoku.domain.generator.SudokuGenerator.GeneratedPuzzle;
import wiki.creeper.creeperSudoku.domain.scoring.Difficulty;
import wiki.creeper.creeperSudoku.game.session.Session;
import wiki.creeper.creeperSudoku.game.session.SessionManager;
import wiki.creeper.creeperSudoku.game.session.SessionMode;
import wiki.creeper.creeperSudoku.persistence.model.PuzzleRecord;
import wiki.creeper.creeperSudoku.persistence.repo.PuzzleRepo;
import wiki.creeper.creeperSudoku.ranking.LeaderboardService;
import wiki.creeper.creeperSudoku.ranking.SeasonService;
import wiki.creeper.creeperSudoku.ui.hud.HudService;
import wiki.creeper.creeperSudoku.ui.input.ChatUI;
import wiki.creeper.creeperSudoku.ui.inventory.InventoryUI;
import wiki.creeper.creeperSudoku.ui.map.MapRendererService;

public class SudokuCommand implements CommandExecutor, TabCompleter {

    private final CreeperSudoku plugin;
    private final SessionManager sessionManager;
    private final MapRendererService mapRendererService;
    private final HudService hudService;
    private final InventoryUI inventoryUI;
    private final ChatUI chatUI;
    private final MessageService messageService;
    private final DailyPuzzleService dailyPuzzleService;
    private final LeaderboardService leaderboardService;
    private final SeasonService seasonService;
    private final SudokuGenerator generator;
    private final PuzzleRepo puzzleRepo;

    public SudokuCommand(CreeperSudoku plugin, SessionManager sessionManager, MapRendererService mapRendererService,
                         HudService hudService, InventoryUI inventoryUI, ChatUI chatUI, MessageService messageService,
                         DailyPuzzleService dailyPuzzleService, LeaderboardService leaderboardService,
                         SeasonService seasonService, SudokuGenerator generator, PuzzleRepo puzzleRepo) {
        this.plugin = plugin;
        this.sessionManager = sessionManager;
        this.mapRendererService = mapRendererService;
        this.hudService = hudService;
        this.inventoryUI = inventoryUI;
        this.chatUI = chatUI;
        this.messageService = messageService;
        this.dailyPuzzleService = dailyPuzzleService;
        this.leaderboardService = leaderboardService;
        this.seasonService = seasonService;
        this.generator = generator;
        this.puzzleRepo = puzzleRepo;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            messageService.send(sender, "messages.command.player_only");
            return true;
        }

        if (args.length == 0) {
            startSolo(player, Difficulty.EASY);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "start" -> {
                Difficulty difficulty = parseDifficulty(args.length > 1 ? args[1] : null);
                startSolo(player, difficulty);
            }
            case "daily" -> {
                Difficulty difficulty = parseDifficulty(args.length > 1 ? args[1] : null);
                startDaily(player, difficulty);
            }
            case "rank" -> {
                String scope = args.length > 1 ? args[1].toLowerCase(Locale.ROOT) : "global";
                sendLeaderboard(player, scope);
            }
            case "leave" -> {
                sessionManager.leave(player);
                hudService.clear(player);
                messageService.send(player, "messages.session.leave");
            }
            case "undo" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.undo(session).ifPresent(move -> session.setSelection(player.getUniqueId(), move.index()));
                mapRendererService.redrawBoard(session);
                hudService.update(player, session);
                messageService.send(player, "messages.session.undo");
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "redo" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.redo(session).ifPresent(move -> session.setSelection(player.getUniqueId(), move.index()));
                mapRendererService.redrawBoard(session);
                hudService.update(player, session);
                messageService.send(player, "messages.session.redo");
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "hint" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                sessionManager.hint(session, player).ifPresentOrElse(hint -> {
                            session.setSelection(player.getUniqueId(), hint.index());
                            hudService.update(player, session);
                            messageService.send(player, "messages.session.hint.result",
                                    formatCoordinate(session, hint.index()),
                                    hint.value());
                        },
                        () -> messageService.send(player, "messages.session.hint.none"));
                mapRendererService.redrawBoard(session);
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "gui" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                if (args.length > 1) {
                    Optional<Integer> coordinate = parseCoordinate(args[1], session);
                    if (coordinate.isEmpty()) {
                        messageService.send(player, "messages.session.select.invalid");
                        return;
                    }
                    sessionManager.select(session, player, coordinate.get());
                    mapRendererService.redrawBoard(session);
                    messageService.send(player, "messages.session.select", formatCoordinate(coordinate.get(), session));
                }
                inventoryUI.openNumberPad(player, session, session.noteMode(player.getUniqueId()), session.selection(player.getUniqueId()));
                chatUI.sendNumberPad(player);
                messageService.send(player, "messages.command.gui.open");
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "note" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                boolean enabled = sessionManager.toggleNoteMode(session, player);
                mapRendererService.redrawBoard(session);
                messageService.send(player, enabled ? "messages.session.note.enabled" : "messages.session.note.disabled");
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "select" -> sessionManager.sessionByPlayer(player).ifPresentOrElse(session -> {
                if (args.length < 2) {
                    messageService.send(player, "messages.session.select.invalid");
                    return;
                }
                Optional<Integer> coordinate = parseCoordinate(args[1], session);
                if (coordinate.isEmpty()) {
                    messageService.send(player, "messages.session.select.invalid");
                    return;
                }
                sessionManager.select(session, player, coordinate.get());
                mapRendererService.redrawBoard(session);
                messageService.send(player, "messages.session.select", formatCoordinate(coordinate.get(), session));
            }, () -> messageService.send(player, "messages.session.no_active"));
            case "versus" -> {
                if (!player.hasPermission("sudoku.play.versus")) {
                    messageService.send(player, "messages.admin.permission");
                    break;
                }
                if (args.length < 2) {
                    messageService.send(player, "messages.session.versus.usage");
                    break;
                }
                Player opponent = Bukkit.getPlayerExact(args[1]);
                if (opponent == null || opponent.equals(player)) {
                    messageService.send(player, "messages.session.versus.target");
                    break;
                }
                Difficulty difficulty = parseDifficulty(args.length > 2 ? args[2] : null);
                startVersus(player, opponent, difficulty);
                break;
            }
            case "admin" -> handleAdmin(sender, args);
            default -> messageService.send(player, "messages.command.unknown");
        }
        return true;
    }

    private void startSolo(Player player, Difficulty difficulty) {
        sessionManager.sessionByPlayer(player).ifPresent(sessionManager::leave);
        Session session = sessionManager.create(SessionMode.SOLO, difficulty);
        sessionManager.join(session, player);
        mapRendererService.giveBoardMap(session, player);
        findFirstEmptyCell(session.boardState()).ifPresent(index -> sessionManager.select(session, player, index));
        mapRendererService.redrawBoard(session);
        hudService.update(player, session);
        messageService.send(player, "messages.session.start", difficulty.name().toLowerCase(Locale.ROOT));
    }

    private void startDaily(Player player, Difficulty difficulty) {
        PuzzleRecord record = dailyPuzzleService.ensureDailyPuzzle(difficulty);
        sessionManager.sessionByPlayer(player).ifPresent(sessionManager::leave);
        Session session = sessionManager.createFromRecord(SessionMode.SOLO, record);
        sessionManager.join(session, player);
        mapRendererService.giveBoardMap(session, player);
        findFirstEmptyCell(session.boardState()).ifPresent(index -> sessionManager.select(session, player, index));
        mapRendererService.redrawBoard(session);
        hudService.update(player, session);
        messageService.send(player, "messages.session.daily.start", difficulty.name().toLowerCase(Locale.ROOT));
    }

    private void startVersus(Player player, Player opponent, Difficulty difficulty) {
        sessionManager.sessionByPlayer(player).ifPresent(sessionManager::leave);
        sessionManager.sessionByPlayer(opponent).ifPresent(sessionManager::leave);
        Session session = sessionManager.create(SessionMode.VERSUS, difficulty);
        sessionManager.join(session, player);
        sessionManager.join(session, opponent);
        mapRendererService.giveBoardMap(session, player);
        mapRendererService.giveBoardMap(session, opponent);
        findFirstEmptyCell(session.boardState()).ifPresent(index -> {
            sessionManager.select(session, player, index);
            sessionManager.select(session, opponent, index);
        });
        mapRendererService.redrawBoard(session);
        hudService.update(player, session);
        hudService.update(opponent, session);
        messageService.send(player, "messages.session.versus.start", opponent.getName(), difficulty.name().toLowerCase(Locale.ROOT));
        messageService.send(opponent, "messages.session.versus.start", player.getName(), difficulty.name().toLowerCase(Locale.ROOT));
    }

    private void sendLeaderboard(Player player, String scopeRaw) {
        String scopeKey = switch (scopeRaw) {
            case "daily" -> seasonService.dailyKey();
            case "weekly" -> seasonService.weeklyKey();
            case "season" -> seasonService.seasonKey();
            default -> seasonService.globalKey();
        };
        List<LeaderboardService.LeaderboardEntry> entries = leaderboardService.topEntries(scopeKey);
        if (entries.isEmpty()) {
            messageService.send(player, "messages.leaderboard.none");
            return;
        }
        String label = switch (scopeRaw) {
            case "daily" -> messageService.message("messages.leaderboard.label.daily");
            case "weekly" -> messageService.message("messages.leaderboard.label.weekly");
            case "season" -> messageService.message("messages.leaderboard.label.season");
            default -> messageService.message("messages.leaderboard.label.global");
        };
        messageService.send(player, "messages.leaderboard.header", label, entries.size());
        entries.forEach(entry -> {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(entry.playerId());
            String name = offlinePlayer.getName() != null ? offlinePlayer.getName() : entry.playerId().toString();
            messageService.send(player, "messages.leaderboard.entry", entry.rank(), name, entry.score(), entry.timeMs() / 1000);
        });
    }

    private void handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("sudoku.admin.base")) {
            messageService.send(sender, "messages.admin.permission");
            return;
        }
        if (args.length < 2) {
            messageService.send(sender, "messages.command.unknown");
            return;
        }
        String action = args[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case "reload" -> {
                plugin.reloadConfig();
                messageService.send(sender, "messages.admin.reload");
            }
            case "generate" -> {
                if (!sender.hasPermission("sudoku.admin.generate")) {
                    messageService.send(sender, "messages.admin.permission");
                    return;
                }
                int count = args.length > 2 ? parseInt(args[2], 1) : 1;
                Difficulty difficulty = args.length > 3 ? parseDifficulty(args[3]) : Difficulty.NORMAL;
                for (int i = 0; i < count; i++) {
                    GeneratedPuzzle puzzle = generator.generate(difficulty);
                    puzzleRepo.save(new PuzzleRecord(UUID.fromString(puzzle.puzzleId()),
                            "classic", puzzle.boardState().size(), serializeBoard(puzzle.boardState()),
                            "{}", difficulty, 0, Instant.now()));
                }
                messageService.send(sender, "messages.admin.generate", count);
            }
            default -> messageService.send(sender, "messages.command.unknown");
        }
    }

    private String serializeBoard(wiki.creeper.creeperSudoku.domain.board.BoardState board) {
        StringBuilder builder = new StringBuilder(board.cellCount());
        for (int i = 0; i < board.cellCount(); i++) {
            builder.append(board.getValue(i));
        }
        return builder.toString();
    }

    private int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private Optional<Integer> parseCoordinate(String token, Session session) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        token = token.trim().replace("-", "");
        char letter = 0;
        char digit = 0;
        for (char ch : token.toCharArray()) {
            if (Character.isLetter(ch) && letter == 0) {
                letter = Character.toUpperCase(ch);
            } else if (Character.isDigit(ch) && digit == 0) {
                digit = ch;
            }
        }
        if (letter < 'A' || digit < '1') {
            return Optional.empty();
        }
        int column = letter - 'A';
        int row = digit - '1';
        BoardState board = session.boardState();
        if (row < 0 || row >= board.size() || column < 0 || column >= board.size()) {
            return Optional.empty();
        }
        return Optional.of(row * board.size() + column);
    }

    private String formatCoordinate(int index, Session session) {
        int row = index / session.boardState().size();
        int column = index % session.boardState().size();
        return String.format("%c%d", 'A' + column, row + 1);
    }

    private Optional<Integer> findFirstEmptyCell(BoardState board) {
        for (int i = 0; i < board.cellCount(); i++) {
            if (board.getValue(i) == 0) {
                return Optional.of(i);
            }
        }
        return Optional.empty();
    }

    private Difficulty parseDifficulty(String raw) {
        if (raw == null) {
            return Difficulty.EASY;
        }
        try {
            return Difficulty.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return Difficulty.EASY;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("start", "daily", "rank", "leave", "undo", "redo", "hint", "gui", "note", "admin");
        }
        if (args.length == 2) {
            return switch (args[0].toLowerCase(Locale.ROOT)) {
                case "start", "daily" -> Arrays.stream(Difficulty.values()).map(Enum::name).toList();
                case "rank" -> List.of("global", "season", "weekly", "daily");
                case "versus" -> Bukkit.getOnlinePlayers().stream()
                        .filter(p -> !p.getName().equalsIgnoreCase(sender.getName()))
                        .map(Player::getName)
                        .toList();
                case "admin" -> List.of("reload", "generate");
                default -> List.of();
            };
        }
        if (args.length == 3 && "versus".equalsIgnoreCase(args[0])) {
            return Arrays.stream(Difficulty.values()).map(Enum::name).toList();
        }
        if (args.length == 3 && "admin".equalsIgnoreCase(args[0]) && "generate".equalsIgnoreCase(args[1])) {
            return List.of("1", "5", "10");
        }
        if (args.length == 4 && "admin".equalsIgnoreCase(args[0]) && "generate".equalsIgnoreCase(args[1])) {
            return Arrays.stream(Difficulty.values()).map(Enum::name).toList();
        }
        return List.of();
    }
}
