#!/usr/bin/env bash
# Decompiles Minecraft and copies the classes this mod touches to build/agent-sources, so an agent without access to
# Mojang's or Fabric's servers can read the real 26.x code. Run from a mod folder; only runs for commits whose message says [dump-sources:<folder>].
set -u
./gradlew genSources --no-configuration-cache > genSources.log 2>&1 || { tail -50 genSources.log; }
dest=build/agent-sources
mkdir -p "$dest"
find ~/.gradle .gradle -name '*.jar' -path '*minecraft*' -name '*sources*' 2>/dev/null > "$dest/minecraft-source-jars.txt"
mc=$(grep -m1 -E 'common|merged' "$dest/minecraft-source-jars.txt" || true)
client=$(grep -m1 -E 'clientOnly' "$dest/minecraft-source-jars.txt" || true)
if [ -n "$client" ]; then
	(cd "$dest" && unzip -q -o "$OLDPWD/$client" 'net/minecraft/client/gui/screens/inventory/tooltip/*' || true)
fi
if [ -n "$mc" ]; then
	mc="$PWD/$mc"
	(cd "$dest" && unzip -q -o "$mc" \
		'net/minecraft/world/level/block/entity/CampfireBlockEntity.java' \
		'net/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity.java' \
		'net/minecraft/world/level/block/entity/SmokerBlockEntity.java' \
		'net/minecraft/world/level/block/entity/BlockEntity.java' \
		'net/minecraft/world/level/block/CampfireBlock.java' \
		'net/minecraft/world/level/block/AbstractFurnaceBlock.java' \
		'net/minecraft/world/level/block/state/BlockBehaviour.java' \
		'net/minecraft/world/food/*' \
		'net/minecraft/core/component/*' \
		'net/minecraft/world/item/component/TooltipProvider.java' \
		'net/minecraft/world/item/component/TooltipDisplay.java' \
		'net/minecraft/world/item/ItemStack.java' \
		'net/minecraft/world/item/Item.java' \
		'net/minecraft/world/item/crafting/CampfireCookingRecipe.java' \
		'net/minecraft/world/item/crafting/AbstractCookingRecipe.java' \
		'net/minecraft/world/Containers.java' \
		'net/minecraft/gametest/framework/GameTestHelper.java' \
		'net/minecraft/network/codec/ByteBufCodecs.java' \
		'net/minecraft/world/level/Level.java' \
		'net/minecraft/world/level/block/entity/BlockEntityType.java' \
		'net/minecraft/world/item/crafting/SingleItemRecipe.java' \
		'net/minecraft/world/item/crafting/RecipeHolder.java' \
		'net/minecraft/world/item/ItemStackTemplate.java' \
		'net/minecraft/world/level/gamerules/*' \
		'net/minecraft/core/registries/BuiltInRegistries.java' \
		'net/minecraft/core/registries/Registries.java' || true)
fi
find ~/.gradle .gradle -name 'fabric-*-sources.jar' 2>/dev/null | grep -E 'data-attachment|item-api|gametest|gamerule|resource-conditions' > "$dest/fabric-source-jars.txt" || true
while read -r jar; do case "$jar" in /*) ;; *) jar="$PWD/$jar" ;; esac; (cd "$dest" && unzip -q -o "$jar" 'net/fabricmc/*' -x '*/impl/*' || true); done < "$dest/fabric-source-jars.txt"
cp genSources.log "$dest/" || true
