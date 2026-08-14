package com.app.pulse.cli;

import com.app.pulse.service.PulseChatService;

import reactor.core.Disposable;

import java.util.concurrent.atomic.AtomicReference;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.springframework.stereotype.Component;

@Component
public class PulseCLI {
    public final PulseChatService pulseChatService;

    public PulseCLI(PulseChatService pulseChatService) {
        this.pulseChatService = pulseChatService;
    }

    public void start() throws Exception {

        Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build();

        LineReader reader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();

        AtomicReference<Disposable> activeStream = new AtomicReference<>();

        terminal.handle(Terminal.Signal.INT, signal -> {

            Disposable disposable = activeStream.get();

            if (disposable != null && !disposable.isDisposed()) {
                disposable.dispose();

                terminal.writer().println();
                terminal.writer().println("^C");
                terminal.writer().flush();
            }
        });

        terminal.writer().println("██████╗ ██╗   ██╗██╗     ███████╗███████╗");
        terminal.writer().println("██╔══██╗██║   ██║██║     ██╔════╝██╔════╝");
        terminal.writer().println("██████╔╝██║   ██║██║     ███████╗█████╗  ");
        terminal.writer().println("██╔═══╝ ██║   ██║██║     ╚════██║██╔══╝  ");
        terminal.writer().println("██║     ╚██████╔╝███████╗███████║███████╗");
        terminal.writer().println("╚═╝      ╚═════╝ ╚══════╝╚══════╝╚══════╝");
        terminal.writer().flush();

        while (true) {

            try {

                String input = reader.readLine("Pulse:> ");

                if (input.isBlank()) {
                    continue;
                }

                if (input.equalsIgnoreCase("exit")) {
                    break;
                }

                Disposable disposable = pulseChatService.ask(input)
                        .doOnNext(chunk -> {
                            terminal.writer().print(chunk);
                            terminal.writer().flush();
                        })
                        .subscribe();

                activeStream.set(disposable);

                while (!disposable.isDisposed()) {
                    Thread.sleep(50);
                }

                activeStream.set(null);

            } catch (UserInterruptException e) {

                terminal.writer().println("^C");
                terminal.writer().flush();
            }
        }

        terminal.close();
    }
}
