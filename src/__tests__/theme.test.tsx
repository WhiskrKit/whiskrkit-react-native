import { beforeEach, describe, expect, it, jest } from '@jest/globals';
import { setTheme, type WhiskrKitTheme } from '../index';
import NativeWhiskrkit from '../NativeWhiskrkit';

jest.mock('../NativeWhiskrkit', () => ({
  __esModule: true,
  default: { setTheme: jest.fn() },
}));

const native = jest.mocked(NativeWhiskrkit);

function sent(theme: WhiskrKitTheme) {
  setTheme(theme);
  return native.setTheme.mock.lastCall?.[0];
}

beforeEach(() => {
  jest.clearAllMocks();
});

describe('setTheme', () => {
  it('sends null to restore the default look', () => {
    setTheme(null);
    expect(native.setTheme).toHaveBeenCalledWith(null);
  });

  it('leaves out everything that is not set', () => {
    expect(sent({})).toEqual({ light: {}, dark: {} });
  });

  it('sends every role and radius', () => {
    const colors = {
      accent: '#010203',
      onAccent: '#040506',
      background: '#ffffff',
      text: '#070809',
      secondaryText: 'rgba(10, 11, 12, 0.5)',
      selection: 'red',
    };
    const expected = {
      accent: 0xff010203,
      onAccent: 0xff040506,
      background: 0xffffffff,
      text: 0xff070809,
      secondaryText: 0x800a0b0c,
      selection: 0xffff0000,
      selectionBackground: 0xffe6e6e6,
    };
    expect(
      sent({ colors, buttonCornerRadius: 0, toastCornerRadius: 16.5 })
    ).toEqual({
      light: expected,
      dark: expected,
      buttonCornerRadius: 0,
      toastCornerRadius: 16.5,
    });
  });

  it('uses the light value for a role missing from darkColors', () => {
    expect(
      sent({
        colors: { text: '#111111', secondaryText: '#222222' },
        darkColors: { text: '#eeeeee' },
      })
    ).toEqual({
      light: { text: 0xff111111, secondaryText: 0xff222222 },
      dark: { text: 0xffeeeeee, secondaryText: 0xff222222 },
    });
  });

  it('keeps the light defaults when only darkColors is set', () => {
    expect(sent({ darkColors: { text: '#eeeeee' } })).toEqual({
      light: {},
      dark: { text: 0xffeeeeee },
    });
  });

  it('derives onAccent and selection from accent, per mode', () => {
    expect(
      sent({
        colors: { accent: '#0066CC' },
        darkColors: { accent: '#F5C542' },
      })
    ).toEqual({
      light: {
        accent: 0xff0066cc,
        onAccent: 0xffffffff,
        selection: 0xff0066cc,
      },
      dark: {
        accent: 0xfff5c542,
        onAccent: 0xff000000,
        selection: 0xfff5c542,
      },
    });
  });

  it('raises the option background from a dark custom background', () => {
    expect(sent({ colors: { background: '#1B1B2F' } })).toMatchObject({
      light: { selectionBackground: 0xff323244 },
    });
  });

  it('sends the font family', () => {
    expect(sent({ fontFamily: 'Raleway' })).toEqual({
      light: {},
      dark: {},
      fontFamily: 'Raleway',
    });
  });

  it('rejects a font family that is empty or not a string', () => {
    for (const fontFamily of ['', ' ', 400]) {
      expect(() => setTheme({ fontFamily: fontFamily as string })).toThrow(
        TypeError
      );
    }
    expect(native.setTheme).not.toHaveBeenCalled();
  });

  it('rejects values that are not color strings', () => {
    for (const accent of ['nope', '', 123, {}]) {
      expect(() => setTheme({ colors: { accent: accent as string } })).toThrow(
        TypeError
      );
    }
    expect(() => setTheme({ darkColors: { text: 'nope' } })).toThrow(
      /darkColors\.text/
    );
    expect(native.setTheme).not.toHaveBeenCalled();
  });

  it('rejects radii that are negative, not finite or not numbers', () => {
    for (const radius of [-1, NaN, Infinity, '8']) {
      expect(() => setTheme({ buttonCornerRadius: radius as number })).toThrow(
        TypeError
      );
      expect(() => setTheme({ toastCornerRadius: radius as number })).toThrow(
        TypeError
      );
    }
    expect(native.setTheme).not.toHaveBeenCalled();
  });
});
