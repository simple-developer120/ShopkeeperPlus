package de.shop.platform;

/** Platform independent handle of a repeating / delayed task. */
public interface TaskHandle {

    void cancel();

    TaskHandle NOOP = () -> { };
}
