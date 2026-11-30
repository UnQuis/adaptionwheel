package ru.adaptionwheel.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;

import java.util.List;

/** 1.20.2 stand-in for the later BlockDropsEvent, posted from BlockDropsMixin. */
public final class BlockDropsEvent extends Event {
    private final Entity breaker;
    private final BlockState state;
    private final List<ItemEntity> drops;
    private int droppedExperience;

    public BlockDropsEvent(Entity breaker, BlockState state, List<ItemEntity> drops) {
        this.breaker = breaker;
        this.state = state;
        this.drops = drops;
    }

    public Entity getBreaker() { return breaker; }
    public BlockState getState() { return state; }
    public List<ItemEntity> getDrops() { return drops; }
    public int getDroppedExperience() { return droppedExperience; }
    public void setDroppedExperience(int value) { this.droppedExperience = value; }
}
