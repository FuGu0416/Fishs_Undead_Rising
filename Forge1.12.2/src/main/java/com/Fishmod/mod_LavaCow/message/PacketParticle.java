package com.Fishmod.mod_LavaCow.message;

import java.util.Random;

import com.Fishmod.mod_LavaCow.mod_LavaCow;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketParticle implements IMessage, IMessageHandler<PacketParticle, IMessage> {

	public byte particleType;
	public double posX;
	public double posY;
	public double posZ;

	public PacketParticle() {
	}
	
	public PacketParticle(EnumParticleTypes particleType, double posX, double posY, double posZ) {
		this.particleType = (byte) particleType.getParticleID();
		this.posX = posX;
		this.posY = posY;
		this.posZ = posZ;
	}

	/** Shows one particle to the players around it, in the dimension of {@code source} only. Does nothing on the client. */
	public static void sendNear(Entity source, EnumParticleTypes particleType, double posX, double posY, double posZ) {
		if (source.world.isRemote) {
			return;
		}

		mod_LavaCow.NETWORK_WRAPPER.sendToAllAround(new PacketParticle(particleType, posX, posY, posZ), new NetworkRegistry.TargetPoint(source.dimension, posX, posY, posZ, 64.0D));
	}

	@Override
	public IMessage onMessage(PacketParticle message, MessageContext ctx) {
		// Packets arrive on the network thread, particles may only be added on the client thread.
		FMLCommonHandler.instance().getWorldThread(ctx.netHandler).addScheduledTask(() -> spawn(message));
		return null;
	}

	private static void spawn(PacketParticle message) {
		WorldClient world = FMLClientHandler.instance().getWorldClient();

		if (world == null)
			return;

		Random rand = world.rand;
		world.spawnParticle(EnumParticleTypes.getParticleFromId(message.particleType), false, message.posX, message.posY, message.posZ, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		particleType = buf.readByte();
		posX = buf.readDouble();
		posY = buf.readDouble();
		posZ = buf.readDouble();		
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(particleType);
		buf.writeDouble(posX).writeDouble(posY).writeDouble(posZ);
	}
}
