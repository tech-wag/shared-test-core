package com.example.qe.core;

public final class ModuleNotEnabledException extends IllegalStateException {
    public ModuleNotEnabledException(String module) {
        super("The '" + module + "' module is not enabled for this project. Add it to stc.modules in "
                + CoreConfig.FILE_NAME + " and add the libraries the module needs to your pom.xml.");
    }
}
