package com.moshy.gator.internal.io;

import java.io.IOException;

@FunctionalInterface
public interface CheckedCallback {
    void get() throws IOException;
}
