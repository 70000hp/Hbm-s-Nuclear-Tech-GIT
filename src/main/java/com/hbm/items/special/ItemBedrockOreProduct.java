package com.hbm.items.special;

import java.util.List;
import java.util.Locale;

import com.hbm.items.BedrockOreEnums.*;
import com.hbm.items.ModItems;
import com.hbm.util.EnumUtil;
import com.hbm.util.i18n.I18nUtil;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import com.hbm.inventory.material.Mats.MaterialStack;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.material.NTMMaterial.SmeltingBehavior;
import com.hbm.lib.RefStrings;
import com.hbm.render.icon.RGBMutatorInterpolatedComponentRemap;
import com.hbm.render.icon.TextureAtlasSpriteMutatable;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemBedrockOreProduct extends Item {

	public IIcon[] icons = new IIcon[BedrockOreProduct.values().length];
	public ItemBedrockOreProduct() {
		this.setHasSubtypes(true);
		this.setMaxDamage(0);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void registerIcons(IIconRegister reg) {


		if(reg instanceof TextureMap) {
			TextureMap map = (TextureMap) reg;

			for(int i = 0; i < BedrockOreProduct.values().length; i++) {
				BedrockOreProduct type = BedrockOreProduct.values()[i];
				String placeholderName = RefStrings.MODID + ":bedrock_ore_product";
				TextureAtlasSpriteMutatable mutableIcon = new TextureAtlasSpriteMutatable(placeholderName, new RGBMutatorInterpolatedComponentRemap(0xFFFFFF, 0x505050, type.light, type.dark));
				map.setTextureEntry(placeholderName + "_" + type.suffix + "-" + i, mutableIcon);
				this.icons[i * BedrockOreProduct.values().length] = mutableIcon;
			}
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void getSubItems(Item item, CreativeTabs tab, List list) {

		for(int i = 0; i < BedrockOreProduct.values().length; i++) {
			BedrockOreProduct type = BedrockOreProduct.values()[i];
			list.add(this.make(type));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public IIcon getIconFromDamage(int meta) {
		int icon = this.getType(meta).ordinal();
		return icons[icon];
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		int meta = stack.getItemDamage();
		return StatCollector.translateToLocalFormatted(this.getUnlocalizedNameInefficiently(stack) + ".type." + this.getType(meta).suffix + ".name");
	}

	public static class BedrockOreOutput {
		public NTMMaterial mat;
		public int amount;
		public BedrockOreOutput(NTMMaterial mat, int amount) {
			this.mat = mat;
			this.amount = amount;
		}
	}

	/*public static enum BedrockOreType {
		//												primary									sulfuric															solvent																		radsolvent
		HEMATITE(	0xFFFFFF, 0x353535, "light",	MAT_IRON, 9),
		CHALCOPYRITE(	0x868686, 0x000000, "heavy",	MAT_TUNGSTEN, 9),
		BAUXITE(		0xE6E6B6, 0x1C1C00, "rare",		,	),
		WOLFRAMITE(		0xC1C7BD, 0x2B3227, "actinide",	MAT_URANIUM, 4),
		PITCHBLENDE(		0xAFAFAF, 0x0F0F0F, "nonmetal",	MAT_COAL, 9),		,
		CRYSTALLINE(	0xE2FFFA, 0x1E8A77, "crystal",	MAT_REDSTONE, 9),	);
		//sediment

		public int light;
		public int dark;
		public String suffix;
		public BedrockOreOutput primary1, primary2;
		public BedrockOreOutput byproductAcid1, byproductAcid2, byproductAcid3;
		public BedrockOreOutput byproductSolvent1, byproductSolvent2, byproductSolvent3;
		public BedrockOreOutput byproductRad1, byproductRad2, byproductRad3;

		private BedrockOreType(int light, int dark, String suffix, BedrockOreOutput p1, BedrockOreOutput p2, BedrockOreOutput bA1, BedrockOreOutput bA2, BedrockOreOutput bA3, BedrockOreOutput bS1, BedrockOreOutput bS2, BedrockOreOutput bS3, BedrockOreOutput bR1, BedrockOreOutput bR2, BedrockOreOutput bR3) {
			this.light = light;
			this.dark = dark;
			this.suffix = suffix;
			this.primary1 = p1; this.primary2 = p2;
			this.byproductAcid1 = bA1; this.byproductAcid2 = bA2; this.byproductAcid3 = bA3;
			this.byproductSolvent1 = bS1; this.byproductSolvent2 = bS2; this.byproductSolvent3 = bS3;
			this.byproductRad1 = bR1; this.byproductRad2 = bR2; this.byproductRad3 = bR3;
		}
	}*/



	public static MaterialStack toFluid(BedrockOreOutput o, double amount) {
		if(o.mat != null && o.mat.smeltable == SmeltingBehavior.SMELTABLE) {
			return new MaterialStack(o.mat, (int) Math.ceil(MaterialShapes.FRAGMENT.q(o.amount) * amount));
		}
		return null;
	}

	public static ItemStack extract(BedrockOreOutput o, double amount) {
		return new ItemStack(ModItems.bedrock_ore_fragment, Math.min((int) Math.ceil(o.amount * amount), 64), o.mat.id);
	}

	public static ItemStack make(BedrockOreProduct type) {
		return make(type, 1);
	}

	public static ItemStack make(BedrockOreProduct type, int amount) {
		return new ItemStack(ModItems.bedrock_ore, amount, type.ordinal());
	}

	public BedrockOreProduct getType(int meta) {
		return EnumUtil.grabEnumSafely(BedrockOreProduct.class, meta);
	}
}
