package test.lab.client.gui;

import main_classes.Dragon;
import reqres.CommandParams;
import reqres.CommandResponse;
import test.lab.client.DatagramCommandClient;

import java.io.Closeable;
import java.io.IOException;


public class CommandGateway implements Closeable {
    private final DatagramCommandClient networkClient;
    private String login;
    private String password;

    public CommandGateway(DatagramCommandClient networkClient) {
        this.networkClient = networkClient;
    }

    public synchronized CommandResponse authenticate(String command, String login, String password) throws IOException {
        CommandParams params = CommandParams.builder()
                .commandName(command)
                .login(login)
                .password(password)
                .build();
        CommandResponse response = networkClient.send(params);
        if (response.isSuccess()) {
            this.login = login;
            this.password = password;
        }
        return response;
    }

    public synchronized CommandResponse send(String command, String argument, Dragon dragon) throws IOException {
        CommandParams.Builder builder = CommandParams.builder()
                .commandName(command)
                .argument(argument)
                .dragon(dragon)
                .login(login)
                .password(password);
        return networkClient.send(builder.build());
    }

    public synchronized CommandResponse send(CommandParams params) throws IOException {
        CommandParams request = params.toBuilder()
                .login(login)
                .password(password)
                .build();
        return networkClient.send(request);
    }

    public synchronized String getLogin() {
        return login;
    }

    @Override
    public void close() {
        networkClient.close();
    }
}
