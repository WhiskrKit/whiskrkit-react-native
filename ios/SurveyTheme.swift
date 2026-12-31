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
/// `light` and `dark` colors as 0xAARRGGBB numbers and optional corner radii.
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
          font: .body.weight(.medium),
          cornerRadius: buttonRadius ?? 10
        )),
        secondary: .variant(.init(
          backgroundColor: .clear,
          textColor: custom("text", default: .label) ?? Color(.label),
          font: .body,
          cornerRadius: buttonRadius ?? 8
        ))
      ),
      title: .init(font: .title2.weight(.bold), color: text),
      subtitle: .init(font: .headline.weight(.semibold), color: secondaryText),
      headline: .init(font: .headline, color: text),
      subheadline: .init(font: .subheadline, color: secondaryText),
      body: .init(font: .body, color: text)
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
