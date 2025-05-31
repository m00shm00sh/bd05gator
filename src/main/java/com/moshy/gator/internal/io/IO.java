package com.moshy.gator.internal.io;

import java.io.IOException;

public class IO {
    /** Provide more [context] to [IOException] */
    public static <R> R io(String context, CheckedSupplier<R> func) throws IOException {
        try {
            return func.get();
        } catch (IOException e) {
            throw new IOException(context, e);
        }
    }
    /** Provide more [context] to [IOException] */
    public static void io(String context, CheckedCallback func) throws IOException {
        try {
            func.get();
        } catch (IOException e) {
            throw new IOException(context, e);
        }
    }

}

