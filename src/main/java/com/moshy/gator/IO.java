package com.moshy.gator;

import java.io.IOException;

class IO {
    /** Provide more [context] to [IOException] */
    static <R> R io(String context, CheckedSupplier<R> func) throws IOException {
        try {
            return func.get();
        } catch (IOException e) {
            throw new IOException(context, e);
        }
    }
    /** Provide more [context] to [IOException] */
    static void io(String context, CheckedCallback func) throws IOException {
        try {
            func.get();
        } catch (IOException e) {
            throw new IOException(context, e);
        }
    }

}

@FunctionalInterface
interface CheckedSupplier<R> {
    R get() throws IOException;
}
@FunctionalInterface
interface CheckedCallback {
    void get() throws IOException;
}
