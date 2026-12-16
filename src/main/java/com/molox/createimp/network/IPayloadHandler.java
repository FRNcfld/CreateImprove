package com.molox.createimp.network;

@FunctionalInterface
public interface IPayloadHandler<T> {

    void handle(T payload, IPayloadContext context);
}
