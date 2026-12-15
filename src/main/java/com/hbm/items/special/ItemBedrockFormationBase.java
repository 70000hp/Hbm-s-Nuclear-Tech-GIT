package com.hbm.items.special;

import java.util.List;
import java.util.Locale;
import java.util.Random;

import com.hbm.items.ModItems;
import com.hbm.items.tool.ItemOreDensityScanner;
import com.hbm.lib.RefStrings;
import com.hbm.main.MainRegistry;

import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;
import com.hbm.util.EnumUtil;
import com.hbm.util.Tuple.*;
import com.hbm.world.noise.VoronoiNoiseGen;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

import static com.hbm.items.BedrockOreEnums.*;
import static com.hbm.items.BedrockOreEnums.BedrockOreProduct;


public class ItemBedrockFormationBase extends Item {

	public IIcon[] icons = new IIcon[BedrockOreProduct.values().length * ProcessingGrade.values().length];
	public IIcon[] overlays = new IIcon[ProcessingTrait.values().length];

	public ItemBedrockFormationBase() {
		this.setHasSubtypes(true);
		this.setMaxDamage(0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {

		if(reg instanceof TextureMap) {
			TextureMap map = (TextureMap) reg;

			for(int i = 0; i < BedrockFormationType.values().length; i++) {
				BedrockFormationType type = BedrockFormationType.values()[i];
				for(int j = 0; j < type.traits.length; j++) {
					ProcessingGrade grade = ProcessingGrade.values()[j];
					String placeholderName = RefStrings.MODID + ":bedrock_ore_new_" + grade.prefix;
					TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(placeholderName, new RGBMutatorInterpolatedComponentRemap(0xFFFFFF, 0x505050, type.light, type.dark));
					map.setTextureEntry(placeholderName + "-" + (i * BedrockFormationType.values().length + j), mutableIcon);
					this.icons[i * BedrockFormationType.values().length + j] = mutableIcon;
				}
			}
		}

		for(int i = 0; i < overlays.length; i++) {
			ProcessingTrait trait = ProcessingTrait.values()[i];
			overlays[i] = reg.registerIcon(RefStrings.MODID + ":bedrock_ore_overlay." + trait.name().toLowerCase(Locale.US));
		}
	}


	@Override
	@SideOnly(Side.CLIENT)
	public void getSubItems(Item item, CreativeTabs tab, List list) {
		ItemStack ore = new ItemStack(item);
		EntityPlayer player = MainRegistry.proxy.me();
		if (player != null){
			int x = (int) Math.floor(player.posX);
			int z = (int) Math.floor(player.posZ);

			int formationID = getFormation(x, z);
			BedrockFormationType type = BedrockFormationType.values()[formationID];
			Pair<BedrockOreProduct, Double>[] composition = type.composition;

			setFormationType(ore, formationID);
			setOreAmount(ore, (int) Math.floor(player.posX), (int) Math.floor(player.posZ), 1D, composition);
		}
		list.add(ore);

	}

	public static BedrockFormationType getFormationType(ItemStack stack){
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		NBTTagCompound data = stack.getTagCompound();

		return BedrockFormationType.values()[data.getInteger("formationID")];
	}

	public static void setFormationType(ItemStack stack, int formationID) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		NBTTagCompound data = stack.getTagCompound();

		data.setInteger("formation", formationID);
	}

	public static double getOreAmount(ItemStack stack, BedrockOreProduct type) {
		if(!stack.hasTagCompound()) return 0;
		NBTTagCompound data = stack.getTagCompound();
		return data.getDouble(type.suffix);
	}

	public static void setOreAmount(ItemStack stack, int x, int z, double mult, Pair<BedrockOreProduct, Double>[] composition) {
		if(!stack.hasTagCompound()) stack.stackTagCompound = new NBTTagCompound();
		NBTTagCompound data = stack.getTagCompound();

		for(Pair<BedrockOreProduct, Double> type : composition) {
			double oreLevel = (getOreLevel(x, z, type.getKey()) * mult) - type.getValue();
			if(oreLevel > 0.2)
				data.setDouble(type.getKey().suffix, oreLevel);
		}
	}

	@Override
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {

		for(BedrockOreProduct type : BedrockOreProduct.values()) {
			double amount = getOreAmount(stack, type);
			String typeName = StatCollector.translateToLocalFormatted("item.bedrock_ore.type." + type.suffix + ".name");
			list.add(typeName + ": " + ((int) (amount * 100)) / 100D + " (" + ItemOreDensityScanner.getColor(amount) + StatCollector.translateToLocalFormatted(ItemOreDensityScanner.translateDensity(amount)) + EnumChatFormatting.GRAY + ")");
		}
	}

	/**at most 8 distinct richness maps, different ore formations use the same map
	 * if there are ever more than 8 ores per single formation feel free to bonk me in the head**/
	private static final int max_bedrock_ores = 8;
	private static VoronoiNoiseGen formations;
	private static NoiseGeneratorPerlin[] ores = new NoiseGeneratorPerlin[max_bedrock_ores];
	private static NoiseGeneratorPerlin level;

	/**takes the ore level from the ground, not the ores, this is the ore level they should have - adjustments like drill tier*/
	public static double getOreLevel(int x, int z, BedrockOreProduct type) {

		if(level == null) level = new NoiseGeneratorPerlin(new Random(2114043), 4);
		if(ores[type.ordinal()] == null) ores[type.ordinal()] = new NoiseGeneratorPerlin(new Random(2082127 + type.ordinal()), 4);

		double scale = 0.01D;

		return MathHelper.clamp_double(Math.abs(level.func_151601_a(x * scale, z * scale) * ores[type.ordinal()].func_151601_a(x * scale, z * scale)) * 0.05, 0, 2);
	}

	public static int getFormation(int x, int z) {

		if(formations == null) formations  = new VoronoiNoiseGen(8, 2114043);
		double[] noiseInfo = formations.sampleVoronoi(x,z);
		return (int) (Math.abs(noiseInfo[0] + noiseInfo[1] * 4) % (BedrockFormationType.values().length - 1));
	}

	public static double getOres(ItemStack stack, BedrockOreProduct type) {
		if(!stack.hasTagCompound()) return 0;
		NBTTagCompound data = stack.getTagCompound();
		return data.getDouble(type.suffix);
	}

	public static ItemStack make(ProcessingGrade grade, BedrockFormationType type) {
		return make(grade, type, 1);
	}

	public static ItemStack make(ProcessingGrade grade, BedrockFormationType type, int amount) {
		return new ItemStack(ModItems.bedrock_ore, amount, grade.ordinal() << 4 | type.ordinal());
	}

	public ProcessingGrade getGrade(int meta) {
		return EnumUtil.grabEnumSafely(ProcessingGrade.class, meta >> 4);
	}

	public BedrockOreProduct getType(int meta) {
		return EnumUtil.grabEnumSafely(BedrockFormationType.class, meta & 15);
	}

}
