package com.itsjackson.sailing.framework;

import org.rspeer.game.coord.Coord;

public enum PortLocation
{
	MUSA_POINT("Musa Point", 10, Coord.from(2965, 3146, 0)),
	PORT_SARIM("Port Sarim", 1, Coord.from(3056, 3194, 0)),
	PANDEMONIUM("The Pandemonium", 1, Coord.from(3078, 2987, 0)),
	ENTRANA("Entrana", 36, Coord.from(2883, 3336, 0)),
	RUINS_OF_UNKAH("Ruins of Unkah", 48, Coord.from(3143, 2824, 0)),
	RED_ROCK("Red Rock", null,  Coord.from(2814, 2510, 0)),
	ARDOUGNE("Ardougne", 28, Coord.from(2670, 3259, 0)),
	BRIMHAVEN("Brimhaven", 25, Coord.from(2754, 3231, 0)),
	CATHERBY("Catherby", 20, Coord.from(2796, 3408, 0)),
	PORT_KHAZARD("Port Khazard", 30, Coord.from(2688, 3162, 0)),
	CORSAIR_COVE("Corsair Cove", 40, Coord.from(2586, 2844, 0)),
	DEEPFIN_POINT("Deepfin Point", 67, Coord.from(1923, 2752, 0)),
	SUNSET_COAST("Sunset Coast", 44, Coord.from(1506, 2971, 0)),
	ALDARIN("Aldarin", 46, Coord.from(1454, 2977, 0)),
	SUMMER_SHORE("The Summer Shore", 45, Coord.from(3174, 2367, 0)),
	VOID_KNIGHTS_OUTPOST("Void Knights' Outpost", 50, Coord.from(2651, 2683, 0)),
	PORT_TYRAS("Port Tyras", 66, Coord.from(2141, 3115, 0)),
	PORT_ROBERTS("Port Roberts", 50, Coord.from(1858, 3307, 0)),
	LANDS_END("Land's End", 5, Coord.from(1511, 3405, 0)),
	HOSIDIUS("Hosidius", 5, Coord.from(1726, 3447, 0)),
	CIVITAS_ILLA_FORTIS("Civitas illa Fortis", 38, Coord.from(1769, 3144, 0)),
	PORT_PISCARILIUS("Port Piscarilius", 15, Coord.from(1845, 3681, 0)),
	CAIRN_ISLE("Cairn Isle", 42, Coord.from(2745, 2952, 0)),
	PRIFDDINAS("Prifddinas", 70, Coord.from(2158, 3319, 0)),
	PISCATORIS("Piscatoris", 75, Coord.from(2300, 3689, 0)),
	LUNAR_ISLE("Lunar Isle", 76, Coord.from(2157, 3881, 0)),
	RELLEKKA("Rellekka", 62, Coord.from(2630, 3709, 0)),
	JATIZSO("Jatizso", 68, Coord.from(2412, 3776, 0)),
	ETCETERIA("Etceteria", 65, Coord.from(2612, 3836, 0)),
	NEITIZNOT("Neitiznot", 68, Coord.from(2302, 3782, 0)),
	EMPTY("Default", null, Coord.from(0, 0, 0)),
	;

	private final String name;
	private final Integer sailingLevelRequired;
	private final Coord navigationLocation;

	PortLocation(String name, Integer sailingLevelRequired, Coord navigationLocation)
	{
		this.name = name;
		this.sailingLevelRequired = sailingLevelRequired;
		this.navigationLocation = navigationLocation;
	}

    public String getName()
    {
        return name;
    }

    public Integer getSailingLevelRequired() {
        return sailingLevelRequired;
    }

    public Coord getNavigationLocation() {
        return navigationLocation;
    }

    @Override
	public String toString()
	{
		return name;
	}

}