package io.github.lounode.ae2cs.api.linker.broadcast;

/**
 * 广播装置的接收端应当实现此接口
 */
public interface BroadcastReceiverHost extends BandLinkHost {

    int UNLIMITED_CHANNELS = -1;
    int DEFAULT_EXPECTED_CHANNELS = 32;

    /**
     * 当前下游实际需要申请的频道数量（已按自身期望上限裁剪）。
     * 空闲时返回 0，不要再按“有没有设备”直接占满期望频道。
     */
    int getChannelDemand();

    default boolean hasChannelDemand() {
        return getChannelDemand() > 0;
    }

    /**
     * 此接收端期望被分配多少频道
     */
    int getExpectedChannels();
}
