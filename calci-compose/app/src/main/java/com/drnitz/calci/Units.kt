package com.drnitz.calci

// ---------------------------------------------------------------------------
// Unit converter data
// ---------------------------------------------------------------------------
internal data class UnitConv(val label: String, val toBase: (Double) -> Double, val fromBase: (Double) -> Double)
internal data class Category(val name: String, val units: List<UnitConv>)

private fun lin(label: String, f: Double) = UnitConv(label, { it * f }, { it / f })
private fun inv(label: String, f: Double) = UnitConv(label, { f / it }, { f / it })

internal val categories: List<Category> = listOf(
    Category("Length", listOf(
        lin("Millimeter (mm)", 0.001), lin("Centimeter (cm)", 0.01), lin("Meter (m)", 1.0),
        lin("Kilometer (km)", 1000.0), lin("Inch (in)", 0.0254), lin("Foot (ft)", 0.3048),
        lin("Yard (yd)", 0.9144), lin("Mile (mi)", 1609.344), lin("Nautical mile", 1852.0),
        lin("Astronomical unit (AU)", 1.495978707e11), lin("Light year (ly)", 9.4607304725808e15),
        lin("Parsec (pc)", 3.0856775814913673e16))),
    Category("Weight / Mass", listOf(
        lin("Milligram (mg)", 1e-6), lin("Gram (g)", 0.001), lin("Kilogram (kg)", 1.0),
        lin("Tonne (t)", 1000.0), lin("Ounce (oz)", 0.028349523125), lin("Pound (lb)", 0.45359237),
        lin("Stone (st)", 6.35029318), lin("US ton", 907.18474), lin("Imperial ton", 1016.0469088),
        lin("Carat (ct)", 0.0002))),
    Category("Temperature", listOf(
        UnitConv("Celsius (°C)", { it }, { it }),
        UnitConv("Fahrenheit (°F)", { (it - 32) * 5.0 / 9 }, { it * 9.0 / 5 + 32 }),
        UnitConv("Kelvin (K)", { it - 273.15 }, { it + 273.15 }),
        UnitConv("Rankine (°R)", { (it - 491.67) * 5.0 / 9 }, { it * 9.0 / 5 + 459.67 }))),
    Category("Area", listOf(
        lin("Square millimeter (mm²)", 1e-6), lin("Square centimeter (cm²)", 1e-4),
        lin("Square meter (m²)", 1.0), lin("Square kilometer (km²)", 1e6),
        lin("Hectare (ha)", 10000.0), lin("Acre (ac)", 4046.8564224),
        lin("Square foot (ft²)", 0.09290304), lin("Square inch (in²)", 0.00064516),
        lin("Square yard (yd²)", 0.83612736), lin("Square mile (mi²)", 2589988.110336))),
    Category("Volume", listOf(
        lin("Milliliter (mL)", 0.001), lin("Centiliter (cL)", 0.01), lin("Liter (L)", 1.0),
        lin("Cubic meter (m³)", 1000.0), lin("Cubic inch (in³)", 0.016387064),
        lin("Cubic foot (ft³)", 28.316846592), lin("US gallon (gal)", 3.785411784),
        lin("Imperial gallon (gal)", 4.54609), lin("US quart (qt)", 0.946352946),
        lin("US pint (pt)", 0.473176473), lin("US cup", 0.2365882365),
        lin("US fluid ounce (fl oz)", 0.0295735295625), lin("US tablespoon (tbsp)", 0.01478676478125),
        lin("US teaspoon (tsp)", 0.00492892159375))),
    Category("Speed", listOf(
        lin("Meter/second (m/s)", 1.0), lin("Kilometer/hour (km/h)", 0.2777777777777778),
        lin("Mile/hour (mph)", 0.44704), lin("Foot/second (ft/s)", 0.3048),
        lin("Knot (kn)", 0.5144444444444445), lin("Mach (sea level)", 340.29),
        lin("Speed of light (c)", 299792458.0))),
    Category("Time", listOf(
        lin("Nanosecond (ns)", 1e-9), lin("Microsecond (µs)", 1e-6), lin("Millisecond (ms)", 0.001),
        lin("Second (s)", 1.0), lin("Minute (min)", 60.0), lin("Hour (h)", 3600.0),
        lin("Day (d)", 86400.0), lin("Week", 604800.0), lin("Month (avg)", 2629746.0),
        lin("Year (avg)", 31556952.0), lin("Decade", 3.1556952e8), lin("Century", 3.1556952e9))),
    Category("Data / Storage", listOf(
        lin("Bit (b)", 0.125), lin("Byte (B)", 1.0), lin("Kilobyte (KB)", 1000.0),
        lin("Kibibyte (KiB)", 1024.0), lin("Megabyte (MB)", 1e6), lin("Mebibyte (MiB)", 1048576.0),
        lin("Gigabyte (GB)", 1e9), lin("Gibibyte (GiB)", 1073741824.0), lin("Terabyte (TB)", 1e12),
        lin("Tebibyte (TiB)", 1099511627776.0), lin("Petabyte (PB)", 1e15))),
    Category("Energy", listOf(
        lin("Joule (J)", 1.0), lin("Kilojoule (kJ)", 1000.0), lin("Calorie (cal)", 4.184),
        lin("Kilocalorie (kcal)", 4184.0), lin("Watt-hour (Wh)", 3600.0),
        lin("Kilowatt-hour (kWh)", 3.6e6), lin("BTU", 1055.05585262),
        lin("Electronvolt (eV)", 1.602176634e-19), lin("Foot-pound (ft·lb)", 1.3558179483314004))),
    Category("Pressure", listOf(
        lin("Pascal (Pa)", 1.0), lin("Kilopascal (kPa)", 1000.0), lin("Megapascal (MPa)", 1e6),
        lin("Bar", 100000.0), lin("Millibar (mbar)", 100.0), lin("Atmosphere (atm)", 101325.0),
        lin("Torr", 133.32236842105263), lin("Pound/in² (psi)", 6894.757293168),
        lin("mmHg", 133.322387415))),
    Category("Angle", listOf(
        lin("Degree (°)", 1.0), lin("Radian (rad)", 180.0 / Math.PI), lin("Gradian (gon)", 0.9),
        lin("Arcminute (′)", 1.0 / 60), lin("Arcsecond (″)", 1.0 / 3600), lin("Turn (rev)", 360.0))),
    Category("Frequency", listOf(
        lin("Hertz (Hz)", 1.0), lin("Kilohertz (kHz)", 1000.0), lin("Megahertz (MHz)", 1e6),
        lin("Gigahertz (GHz)", 1e9), lin("Terahertz (THz)", 1e12), lin("RPM", 1.0 / 60))),
    Category("Fuel Economy", listOf(
        UnitConv("Kilometers/liter (km/L)", { it }, { it }),
        UnitConv("Miles/gallon US (mpg)", { it * 0.425143707 }, { it / 0.425143707 }),
        UnitConv("Miles/gallon UK (mpg)", { it * 0.35400619 }, { it / 0.35400619 }),
        inv("Liters/100km (L/100km)", 100.0)))
)
