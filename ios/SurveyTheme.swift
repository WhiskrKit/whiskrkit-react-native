//
//  SurveyTheme.swift
//  react-native-whiskrkit
//
//  Copyright (c) 2026 Dennis Vermeulen
//  Licensed under the MIT License. See LICENSE file for details.
//

import SwiftUI
import UIKit
import WhiskrKit

/// Builds a `WhiskrKitTheme` from the map JavaScript sends. The map holds
/// `light` and `dark` colors as 0xAARRGGBB numbers, optional corner radii and a font name.
/// Whatever it leaves out looks the same as `WhiskrKitTheme.systemStyle`.
enum SurveyTheme {
  static func make(from map: [String: Any]) -> WhiskrKitTheme {
    let light = map["light"] as? [String: Any] ?? [:]
    let dark = map["dark"] as? [String: Any] ?? [:]

    /// `nil` when the role is not customized in either mode.
    func custom(_ role: String, default defaultColor: UIColor) -> Color? {
      let lightColor = uiColor(light[role])
      let darkColor = uiColor(dark[role])
      if lightColor == nil && darkColor == nil { return nil }
      return Color(UIColor { traits in
        let color = traits.userInterfaceStyle == .dark ? darkColor : lightColor
        return color ?? defaultColor.resolvedColor(with: traits)
      })
    }

    let accent = custom("accent", default: .label) ?? Color(.label)
    let onAccent = custom("onAccent", default: .systemBackground) ?? Color(.systemBackground)
    let text = custom("text", default: .label) ?? .primary
    let secondaryText = custom("secondaryText", default: .secondaryLabel) ?? .secondary
    let selection = custom("selection", default: .label) ?? Color(.label)
    let selectionBackground = custom("selectionBackground", default: .tertiarySystemBackground)
      ?? Color(.tertiarySystemBackground)
    // Left unset by default, so sheets and full-screen surveys keep the system's background.
    let overlay = custom("background", default: .systemBackground)
      .map { WhiskrKitTheme.ContainerTheme.OverlayView(backgroundColor: $0) }
    let toastBackground = custom("background", default: .secondarySystemBackground)
      ?? Color(.secondarySystemBackground)

    let buttonRadius = cornerRadius(map["buttonCornerRadius"])
    let surveyFont = (map["fontFamily"] as? String).flatMap(SurveyFont.init(named:))
    // The sizes are those of the system text styles at the default text size.
    func custom(_ size: CGFloat, _ weight: UIFont.Weight, _ style: Font.TextStyle) -> Font? {
      surveyFont?.font(size: size, weight: weight, relativeTo: style)
    }

    return WhiskrKitTheme(
      container: .init(
        sheet: overlay,
        fullScreen: overlay,
        toast: .init(
          cornerRadius: cornerRadius(map["toastCornerRadius"]) ?? 8,
          backgroundColor: toastBackground,
          withShadow: false
        )
      ),
      selectionColor: .init(tintColor: selection, backgroundColor: selectionBackground),
      button: .init(
        primary: .variant(.init(
          backgroundColor: accent,
          textColor: onAccent,
          font: custom(17, .medium, .body) ?? .body.weight(.medium),
          cornerRadius: buttonRadius ?? 10
        )),
        secondary: .variant(.init(
          backgroundColor: .clear,
          textColor: custom("text", default: .label) ?? Color(.label),
          font: custom(17, .regular, .body) ?? .body,
          cornerRadius: buttonRadius ?? 8
        ))
      ),
      title: .init(font: custom(22, .bold, .title2) ?? .title2.weight(.bold), color: text),
      subtitle: .init(font: custom(17, .semibold, .headline) ?? .headline.weight(.semibold), color: secondaryText),
      headline: .init(font: custom(17, .semibold, .headline) ?? .headline, color: text),
      subheadline: .init(font: custom(15, .regular, .subheadline) ?? .subheadline, color: secondaryText),
      body: .init(font: custom(17, .regular, .body) ?? .body, color: text)
    )
  }

  static func uiColor(_ raw: Any?) -> UIColor? {
    guard let argb = (raw as? NSNumber)?.int64Value else { return nil }
    func channel(_ shift: Int64) -> CGFloat { CGFloat((argb >> shift) & 0xFF) / 255 }
    return UIColor(red: channel(16), green: channel(8), blue: channel(0), alpha: channel(24))
  }

  private static func cornerRadius(_ raw: Any?) -> CGFloat? {
    (raw as? NSNumber).map { CGFloat($0.doubleValue) }
  }
}
