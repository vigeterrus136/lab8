package reqres;

import main_classes.Dragon;

import java.io.Serializable;
import java.util.UUID;

/**
 * Единый сериализуемый объект параметров команды.
 * <p></p>
 * Клиент отправляет на сервер имя команды, аргумент, объект коллекции и учетные данные пользователя.
 */
public class CommandParams implements Serializable {
    private static final long serialVersionUID = 2L;

    private final String commandName;
    private final String argument;
    private final Dragon dragon;
    private final String rawInput;
    private final String requestId;
    private final String login;
    private final String password;

    private CommandParams(Builder builder) {
        this.commandName = builder.commandName;
        this.argument = builder.argument;
        this.dragon = builder.dragon;
        this.rawInput = builder.rawInput;
        this.requestId = builder.requestId;
        this.login = builder.login;
        this.password = builder.password;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getCommandName() {
        return commandName;
    }

    public String getArgument() {
        return argument;
    }

    public Dragon getDragon() {
        return dragon;
    }

    public String getRawInput() {
        return rawInput;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public boolean hasRequestId() {
        return requestId != null && !requestId.trim().isEmpty();
    }

    public boolean hasArgument() {
        return argument != null && !argument.trim().isEmpty();
    }

    public boolean hasDragon() {
        return dragon != null;
    }

    public boolean hasCredentials() {
        return login != null && !login.trim().isEmpty()
                && password != null && !password.isEmpty();
    }

    public Builder toBuilder() {
        return new Builder()
                .commandName(commandName)
                .argument(argument)
                .dragon(dragon)
                .rawInput(rawInput)
                .requestId(requestId)
                .login(login)
                .password(password);
    }

    /**
     * Builder для {@link CommandParams}.
     */
    public static class Builder {
        private String commandName;
        private String argument;
        private Dragon dragon;
        private String rawInput;
        private String requestId;
        private String login;
        private String password;

        public Builder commandName(String commandName) {
            this.commandName = commandName;
            return this;
        }

        public Builder argument(String argument) {
            this.argument = argument;
            return this;
        }

        public Builder dragon(Dragon dragon) {
            this.dragon = dragon;
            return this;
        }

        public Builder rawInput(String rawInput) {
            this.rawInput = rawInput;
            return this;
        }

        public Builder requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }

        public Builder login(String login) {
            this.login = login;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public CommandParams build() {
            if (requestId == null || requestId.trim().isEmpty()) {
                requestId = UUID.randomUUID().toString();
            }
            return new CommandParams(this);
        }
    }
}
