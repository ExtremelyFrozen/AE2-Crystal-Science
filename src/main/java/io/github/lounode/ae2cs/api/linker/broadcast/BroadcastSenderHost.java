package io.github.lounode.ae2cs.api.linker.broadcast;

/**
 * 实现此接口的对象可以作为广播器的发送端
 */
public interface BroadcastSenderHost extends BandLinkHost {

    /**
     * 该发送端当前实际已经取得、可向频段提供的频道数
     */
    int getCouldSendChannels();

    /**
     * 该发送端当前本地路径还能提供的频道上限（包含已创建虚拟节点占用的部分）
     */
    int getMaxSendableChannels();

    /**
     * 当前希望发送端创建的虚拟节点数（即频段当前需要它承担的发送量）
     */
    int getRequestedSendChannels();

    /**
     * 按频段实际需求调整虚拟节点数；空闲时会收缩到 0。
     */
    void setRequestedSendChannels(int channels);
}
