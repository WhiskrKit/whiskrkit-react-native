//
//  SurveyFont.swift
//  react-native-whiskrkit
//
//  Copyright (c) 2026 Dennis Vermeulen
//  Licensed under the MIT License. See LICENSE file for details.
//

import SwiftUI
import UIKit

/// A bundled font for the survey text. SwiftUI finds a custom font by the
/// PostScript name of one face, so this picks the face closest to each weight.
struct SurveyFont {
  struct Face: Equatable {
    let postScriptName: String
    /// On the scale of `UIFont.Weight`: regular is 0, bold is 0.4.
    let weight: CGFloat
  }

  let faces: [Face]

  /// `nil` when there is no usable face; surveys then keep the system font.
  init?(faces: [Face]) {
    guard !faces.isEmpty else { return nil }
    self.faces = faces
  }

  /// The font at `size`, growing with Dynamic Type like `textStyle` does.
  func font(size: CGFloat, weight: UIFont.Weight, relativeTo textStyle: Font.TextStyle) -> Font {
    .custom(face(closestTo: weight).postScriptName, size: size, relativeTo: textStyle)
  }

  func face(closestTo weight: UIFont.Weight) -> Face {
    faces.min { abs($0.weight - weight.rawValue) < abs($1.weight - weight.rawValue) }!
  }
}

extension SurveyFont {
  /// Finds a font the way React Native's `<Text>` does: by family name
  /// ("Raleway"), or else by the name of one face ("Raleway-SemiBold").
  init?(named name: String) {
    let faceNames = UIFont.fontNames(forFamilyName: name)
    let fonts = (faceNames.isEmpty ? [name] : faceNames).compactMap { UIFont(name: $0, size: 17) }
    if fonts.isEmpty {
      NSLog("[WhiskrKit] Font \"\(name)\" is not in the app. Surveys use the system font.")
    }
    let upright = fonts.filter { !$0.fontDescriptor.symbolicTraits.contains(.traitItalic) }
    self.init(faces: (upright.isEmpty ? fonts : upright).map { font in
      let traits = font.fontDescriptor.object(forKey: .traits) as? [UIFontDescriptor.TraitKey: Any]
      let weight = (traits?[.weight] as? NSNumber).map { CGFloat($0.doubleValue) }
      return Face(postScriptName: font.fontName, weight: weight ?? 0)
    })
  }
}
