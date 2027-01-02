package dev.ethyck.pausewave;

@earlyHookImports@
@presentHookImports@
@shutdownHookImport@

final class ClientHooks {
    static void register() {
        @captureHookRegistration@
        @presentHookRegistration@
        @shutdownHookRegistration@
    }

    @worldHook@

    @frameHook@

    private ClientHooks() {}
}
