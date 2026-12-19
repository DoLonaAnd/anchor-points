package com.claudechat.anchors;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/** One message type for everything: an op code plus a text payload. */
public class Msg implements IMessage {
    // client -> server
    public static final int HELLO = 1, ADD = 2, EDIT = 3, DELETE = 4, TELEPORT = 5;
    // server -> client
    public static final int LIST = 101, TEXT = 102;

    public int op;
    public String data = "";

    public Msg() {}
    public Msg(int op, String data) { this.op = op; this.data = data == null ? "" : data; }

    @Override public void fromBytes(ByteBuf b) { op = b.readInt(); data = ByteBufUtils.readUTF8String(b); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(op); ByteBufUtils.writeUTF8String(b, data); }
}
