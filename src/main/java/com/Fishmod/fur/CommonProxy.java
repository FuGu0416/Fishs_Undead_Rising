package com.Fishmod.fur;

import com.Fishmod.fur.message.MessageBeelzebubBite;
import com.Fishmod.fur.message.MessageMountSpecial;

import net.minecraftforge.network.NetworkDirection;

public class CommonProxy {
	
    public void commonInit() {
    }

    public void clientInit() {
    }
    
    public Object getArmorProperties() {
        return null;
    }
    
    public Object getISTERProperties() {
        return null;
    }

    public void initNetwork() {
		int packetId = 0;
    	mod_LavaCow.NETWORK.messageBuilder(MessageMountSpecial.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
        .encoder(MessageMountSpecial::serialize)
        .decoder(MessageMountSpecial::deserialize)
        .consumerMainThread(MessageMountSpecial::handle)
        .add();
    	mod_LavaCow.NETWORK.messageBuilder(MessageBeelzebubBite.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
        .encoder(MessageBeelzebubBite::serialize)
        .decoder(MessageBeelzebubBite::deserialize)
        .consumerMainThread(MessageBeelzebubBite::handle)
        .add();
    }
}
