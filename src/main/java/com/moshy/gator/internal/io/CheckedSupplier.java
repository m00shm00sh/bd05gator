package com.moshy.gator.internal.io;

import java.io.IOException;

@FunctionalInterface
public interface CheckedSupplier<R> {
    R get() throws IOException;
}
