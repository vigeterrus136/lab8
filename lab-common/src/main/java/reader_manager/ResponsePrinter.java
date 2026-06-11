package reader_manager;

import main_classes.Dragon;
import reqres.CommandResponse;

/**
 * Печатает response на стороне инициатора запроса.
 */
public final class ResponsePrinter {
    private ResponsePrinter() {
        throw new UnsupportedOperationException("This is an utility class and can not be instantiated");
    }

    public static void print(CommandResponse response) {
        if (response == null) {
            return;
        }

        if (response.hasMessage()) {
            System.out.println(response.getMessage());
        }

        if (response.hasCollection()) {
            for (Dragon dragon : response.getCollection()) {
                System.out.println(dragon);
            }
        }
    }
}
