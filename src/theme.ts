/* eslint-disable no-bitwise -- colors are packed as 0xAARRGGBB */
import { processColor } from 'react-native';

/**
 * Colors for surveys. Every role is optional; what you leave out keeps its
 * default. Values are React Native color strings, such as `'#0066CC'`,
 * `'rgb(0, 102, 204)'` or `'tomato'`. `PlatformColor` is not supported.
 */
export interface WhiskrKitColors {
  /** Background of the primary button. */
  accent?: string;
  /**
   * Text on the primary button. Left out with a custom `accent`, it is black
   * or white, whichever is easier to read on it.
   */
  onAccent?: string;
  /** Background of sheets, full-screen surveys and toasts. */
  background?: string;
  /** Titles, body text and the secondary button. */
  text?: string;
  /** Subtitles and descriptions. */
  secondaryText?: string;
  /** Selected multiple-choice options. Left out, it follows `accent`. */
  selection?: string;
}

/** The look of surveys. See {@link setTheme}. */
export interface WhiskrKitTheme {
  /** Colors for light mode, and for dark mode where `darkColors` has none. */
  colors?: WhiskrKitColors;
  /** Colors that differ in dark mode. */
  darkColors?: WhiskrKitColors;
  /** Corner radius of the primary and secondary buttons, in points or dp. */
  buttonCornerRadius?: number;
  /** Corner radius of toasts, in points or dp. */
  toastCornerRadius?: number;
  /**
   * Font of the survey text. The font must be bundled in the native apps, as
   * for a React Native `<Text>`, and takes the same name as `fontFamily` there.
   */
  fontFamily?: string;
}

const roles = [
  'accent',
  'onAccent',
  'background',
  'text',
  'secondaryText',
  'selection',
] as const satisfies ReadonlyArray<keyof WhiskrKitColors>;

/** Colors as unsigned 0xAARRGGBB numbers, with the derived colors filled in. */
export type NativeColors = Partial<
  Record<(typeof roles)[number] | 'selectionBackground', number>
>;

/** What the native modules receive. A color that is absent is the default. */
export type NativeTheme = {
  light: NativeColors;
  dark: NativeColors;
  buttonCornerRadius?: number;
  toastCornerRadius?: number;
  fontFamily?: string;
};

/**
 * Validates a theme and works out the colors that follow from others, so both
 * native modules only have to fill in defaults.
 */
export function toNativeTheme(theme: WhiskrKitTheme): NativeTheme {
  const colors = parseColors('colors', theme.colors);
  const darkColors = parseColors('darkColors', theme.darkColors);
  const native: NativeTheme = {
    light: withDerivedColors(colors),
    dark: withDerivedColors({ ...colors, ...darkColors }),
  };
  for (const key of ['buttonCornerRadius', 'toastCornerRadius'] as const) {
    const radius: unknown = theme[key];
    if (radius === undefined || radius === null) continue;
    if (typeof radius !== 'number' || !Number.isFinite(radius) || radius < 0) {
      throw new TypeError(
        `WhiskrKit theme "${key}" must be a finite number of 0 or more`
      );
    }
    native[key] = radius;
  }
  const fontFamily: unknown = theme.fontFamily;
  if (fontFamily !== undefined && fontFamily !== null) {
    if (typeof fontFamily !== 'string' || fontFamily.trim() === '') {
      throw new TypeError(
        'WhiskrKit theme "fontFamily" must be the name of a font, such as "Raleway"'
      );
    }
    native.fontFamily = fontFamily;
  }
  return native;
}

function parseColors(
  name: string,
  colors: WhiskrKitColors | undefined
): NativeColors {
  const parsed: NativeColors = {};
  for (const role of roles) {
    const value: unknown = colors?.[role];
    if (value === undefined || value === null) continue;
    const color = typeof value === 'string' ? processColor(value) : null;
    if (typeof color !== 'number') {
      throw new TypeError(
        `WhiskrKit theme "${name}.${role}" must be a color string, such as "#0066CC"`
      );
    }
    // Android's processColor returns a signed number, iOS's an unsigned one.
    parsed[role] = color >>> 0;
  }
  return parsed;
}

function withDerivedColors(colors: NativeColors): NativeColors {
  const derived = { ...colors };
  if (colors.accent !== undefined) {
    derived.onAccent ??= readableOn(colors.accent);
    derived.selection ??= colors.accent;
  }
  if (colors.background !== undefined) {
    derived.selectionBackground = raised(colors.background);
  }
  return derived;
}

function channels(color: number): [number, number, number] {
  return [(color >>> 16) & 0xff, (color >>> 8) & 0xff, color & 0xff];
}

/** Black or white, whichever has the higher WCAG contrast with `color`. */
function readableOn(color: number): number {
  const [r, g, b] = channels(color).map((channel) => {
    const value = channel / 255;
    return value <= 0.04045 ? value / 12.92 : ((value + 0.055) / 1.055) ** 2.4;
  }) as [number, number, number];
  const luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b;
  const contrastWithBlack = (luminance + 0.05) / 0.05;
  const contrastWithWhite = 1.05 / (luminance + 0.05);
  return contrastWithBlack > contrastWithWhite ? 0xff000000 : 0xffffffff;
}

/**
 * The background behind answer options on a custom `background`: that color
 * mixed 10% toward white if it is dark, or toward black if it is light, so
 * custom text stays readable on the options.
 */
function raised(color: number): number {
  const [r, g, b] = channels(color);
  const target = 0.2126 * r + 0.7152 * g + 0.0722 * b < 128 ? 255 : 0;
  const mix = (channel: number) =>
    Math.round(channel + (target - channel) * 0.1);
  const alpha = color >>> 24;
  return ((alpha << 24) | (mix(r) << 16) | (mix(g) << 8) | mix(b)) >>> 0;
}
