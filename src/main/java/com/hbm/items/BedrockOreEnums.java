package com.hbm.items;

import com.hbm.util.Tuple;

import static com.hbm.items.BedrockOreEnums.OreRichness.*;
import static com.hbm.items.BedrockOreEnums.BedrockOreProduct.*;
import static com.hbm.items.BedrockOreEnums.ProcessingTrait.*;
import static com.hbm.items.BedrockOreEnums.ProcessingGrade.*;

public class BedrockOreEnums {

	public static final int none = 0xFFFFFF;
	public static final int roasted = 0xCFCFCF;
	public static final int leached = 0xC3A2A2;
	public static final int washed = 0xDBE2CB;

	public enum BedrockFormationType {
		//												primary									sulfuric															solvent																		radsolvent
		OXIDE(
			0xFFFFFF,
			0x353535,
			"form.oxide",
			new ProcessingGrade[]{CRUSHED, FINE, LEACHED_REGULAR, LEACHED_NAOH, FROTHED, CONCENTRATE},
			new Tuple.Pair<>(HEMATITE, 0.2),
			new Tuple.Pair<>(MALACHITE, 0.0),
			new Tuple.Pair<>(BAUXITE, -0.5)),

		HYDROTHERMAL(
			0x868686,
			0x000000,
			"form.hydrothermal",
			new ProcessingGrade[]{CRUSHED, FINE, LEACHED_REGULAR, ROASTED, FROTHED, CONCENTRATE},
			new Tuple.Pair<>(CHALCOPYRITE, 0.0),
			new Tuple.Pair<>(PYRITE, 0.0),
			new Tuple.Pair<>(GALENA, 0.5)),

		SKARN(
			0xAFAFAF,
			0x0F0F0F,
			"form.skarn",
			new ProcessingGrade[]{CRUSHED, FINE, LEACHED_REGULAR, FROTHED, CONCENTRATE},
			new Tuple.Pair<>(WOLFRAMITE, 0.5),
			new Tuple.Pair<>(PITCHBLENDE, -1.0)),
		SEDIMENTARY(
			0xE2FFFA,
			0x1E8A77,
			"form.sedimentary",
			new ProcessingGrade[]{CRUSHED, FINE, LEACHED_REGULAR, FROTHED, CONCENTRATE},
			new Tuple.Pair<>(COAL, 1.5),
			new Tuple.Pair<>(FLUORITE, -1.5),
			new Tuple.Pair<>(LIMESTONE, 0.0));

		public final int light;
		public final int dark;
		public final String suffix;
		public final Tuple.Pair<BedrockOreProduct, Double>[] composition;
		public final ProcessingGrade[] traits;

		/**the pair's integer is for adjusting ore rates, number is added to richness value**/
		@SafeVarargs
		BedrockFormationType(int light, int dark, String suffix,  ProcessingGrade[] traits , Tuple.Pair<BedrockOreProduct, Double>... composition) {
			this.light = light;
			this.dark = dark;
			this.suffix = suffix;
			this.traits = traits;
			this.composition = composition;

		}
	}

	public enum BedrockOreProduct {
		//												primary									sulfuric															solvent																		radsolvent
		HEMATITE(	 0xFFFFFF, 0x353535, "HEMATITE",     FINE, LEACHED_REGULAR, FROTHED, CONCENTRATE),
		PYRITE(	     0xFFFFFF, 0x353535, "PYRITE",       FINE, LEACHED_REGULAR, FROTHED, ROASTED, CONCENTRATE),
		CHALCOPYRITE(0x868686, 0x000000, "CHALCOPYRITE", FINE, LEACHED_REGULAR, FROTHED, ROASTED, CONCENTRATE),
		MALACHITE(   0x868686, 0x000000, "MALACHITE",    FINE, LEACHED_REGULAR, FROTHED, ROASTED, CONCENTRATE),
		BAUXITE(	 0xE6E6B6, 0x1C1C00, "BAUXITE",      LEACHED_NAOH, FROTHED, CONCENTRATE),
		GALENA( 	 0xE6E6B6, 0x1C1C00, "GALENA",       LEACHED_REGULAR, FROTHED, ROASTED, CONCENTRATE),
		WOLFRAMITE(	 0xC1C7BD, 0x2B3227, "WOLFRAMITE",   FINE, LEACHED_REGULAR, FROTHED, CONCENTRATE),
		PITCHBLENDE( 0xAFAFAF, 0x0F0F0F, "PITCHBLENDE",  FINE, LEACHED_REGULAR, FROTHED, CONCENTRATE),
		FLUORITE(    0xE2FFFA, 0x1E8A77, "FLUORITE",     FINE),
		COAL(        0xE2FFFA, 0x1E8A77, "COAL",         FINE),
		LIMESTONE(   0xE2FFFA, 0x1E8A77, "LIMESTONE",    FINE);
		//sediment

		public int light;
		public int dark;
		public String suffix;
		public ProcessingGrade[] requiredTraits;

		private BedrockOreProduct(int light, int dark, String suffix, ProcessingGrade... traits) {
			this.light = light;
			this.dark = dark;
			this.suffix = suffix;
			this.requiredTraits = traits;

		}
	}

	public enum OreRichness {
		RICH,
		MEDIUM,
		POOR
	}

	public enum ProcessingTrait {
		CRUSH(RICH, MEDIUM, POOR),
		CENTRIFUGE(RICH, MEDIUM, POOR),
		FROTH(RICH, MEDIUM, POOR),
		MISC(RICH, MEDIUM, POOR),
		ROAST(MEDIUM, POOR),
		ELECTRO(RICH, MEDIUM, POOR),
		LEACH_SULF(MEDIUM),
		LEACH_AMMONIA(POOR),
		LEACH_NAOH(MEDIUM);

		public final OreRichness[] richness;

		ProcessingTrait(OreRichness... grades){
			richness = grades;
		}
	}


	public enum ProcessingGrade {
		BASE(none, "base", MISC),//from the slopper
		CRUSHED(none, "crush", CRUSH),
		FINE(none, "fine", CENTRIFUGE),
		FROTHED(none, "frothed", FROTH),
		ROASTED(roasted, "roasted", "fine", ROAST),
		LEACHED_REGULAR(leached, "leachedr", "fine", LEACH_SULF, LEACH_AMMONIA),
		LEACHED_NAOH(leached, "leachedn", "fine", LEACH_NAOH),
		CONCENTRATE(washed, "concentrate", MISC),
		SPECIAL(washed, "special", MISC);

		public int tint;
		//prefixes correspond to nbt tag of process
		public String prefix;
		public String textureName;
		public ProcessingTrait[] traits;

		ProcessingGrade(int tint, String prefix, ProcessingTrait... traits) {
			this.tint = tint;
			this.prefix = prefix;
			this.textureName = prefix;
			this.traits = traits;
		}

		ProcessingGrade(int tint, String prefix, String textureName, ProcessingTrait... traits) {
			this.tint = tint;
			this.prefix = prefix;
			this.textureName = textureName;
			this.traits = traits;
		}
	}


}
