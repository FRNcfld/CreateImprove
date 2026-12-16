package com.molox.createimp;

/**
 * 客户端初始化隔离入口：只有物理客户端才会调用 {@code init()}，
 * 专用服务器上不会加载 {@link CreateImpClient}（及其引用的全部客户端类）。
 */
public final class ClientBootstrap {

    private ClientBootstrap() {
    }

    public static void init() {
        new CreateImpClient();
    }
}
