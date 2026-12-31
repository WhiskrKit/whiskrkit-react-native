![WhiskrKit logo](https://whiskrkit.eu/WhiskrKit_logo.png)
# WhiskrKit for React Native - The purr-fect feedback toolkit for modern apps.

![version](https://img.shields.io/badge/version-0.5.0-blue) ![MIT](https://img.shields.io/badge/license-MIT-green)

WhiskrKit provides a flexible and easy-to-use API for presenting questionnaires and
feedback forms in your React Native applications. This is the React Native wrapper for
[WhiskrKit for iOS](https://whiskrkit.eu) and the [Android SDK](https://whiskrkit.eu);
all three talk to the same backend and share the same survey templates.

Surveys render as fully native UI (toast, sheet, or fullscreen) presented by the native
WhiskrKit SDKs. This package only triggers presentation, no survey UI lives in
JavaScript. It is a thin bridge by design: it exposes exactly what the native SDKs
expose. Like them, it is **fire-and-forget**: calls do not report outcomes, and
failures are logged natively rather than surfaced to JavaScript (see
[Design notes](#design-notes)). The one event is `onSurveyCompleted`, which
tells you when the user submits a survey.

## Features

Surveys are rendered by the native WhiskrKit SDKs, so you get their full feature set
from JavaScript:

* **Multiple question types**: star ratings, thumbs up/down, NPS scales, free text, multiple choice
* **Flexible presentation styles**: toasts (banners), sheets, full-screen forms
* **Fully native UI**: SwiftUI on iOS, Jetpack Compose on Android, with no JavaScript survey UI
* **Backend-driven targeting**: session counts, time intervals, audience percentages, repeat policies
* **Your brand**: colors and corner radii from JavaScript, with separate dark mode colors
* **Offline-safe**: failed submissions queue natively and retry when connectivity returns
* **Accessibility first**: native VoiceOver and TalkBack support on every component

## Requirements

- React Native 0.85+ with the New Architecture (this is a Turbo Module)
- iOS 17+
- Android minSdk 24+

## Installation

```sh
yarn add react-native-whiskrkit
```

### iOS

The native WhiskrKit SDK is distributed as a Swift package, consumed through
the [`cocoapods-spm`](https://github.com/trinhngocthuyen/cocoapods-spm) plugin:

```sh
gem install cocoapods-spm
```

In your app's `Podfile`, declare the plugin and the package source, and make
sure the platform is at least iOS 17:

```ruby
platform :ios, '17.0'
plugin 'cocoapods-spm'

target 'YourApp' do
  spm_pkg "WhiskrKit",
          :url => "https://github.com/whiskrkit/whiskrkit-swift.git",
          :version => "0.3.2"
  # ...
end
```

Then install pods:

```sh
cd ios && pod install
```

### Android

The `eu.whiskrkit:whiskrkit-android` dependency resolves from Maven Central with
no extra setup. Just make sure your app's `minSdkVersion` is 24 or higher.

## Quick start

```tsx
import {
  initialize,
  present,
  checkAndPresent,
  useWhiskrKitSurvey,
} from 'react-native-whiskrkit';

// Once, at startup, e.g. at the top of your root component's mount.
initialize('your-api-key');

// Manual trigger (bypasses eligibility rules): a feedback button,
// a push notification handler, etc.
present('your-survey-id');

// Backend-controlled targeting, your timing: checks eligibility rules
// configured in the dashboard and presents only if the user qualifies.
checkAndPresent('your-survey-id');
```

To present a survey automatically when a screen appears (the equivalent of
SwiftUI's `.whiskrKitSurvey` modifier), call the `useWhiskrKitSurvey` hook
inside that screen's component. It runs an eligibility check on mount:

```tsx
function FeedbackScreen() {
  useWhiskrKitSurvey('your-survey-id');
  return <YourScreen />;
}
```

During development you can use the SDK's built-in mock surveys without a
backend:

```tsx
initialize('any-string', { withMockedSurveys: true });
present('welcome-toast');
```

## API reference

| Method | Parameters | Returns | Platforms |
| --- | --- | --- | --- |
| `initialize(apiKey, options?)` | `apiKey: string`, `options?: { withMockedSurveys?: boolean }` | `void` | iOS, Android |
| `present(surveyId)` | `surveyId: string` | `void` | iOS, Android |
| `checkAndPresent(surveyId)` | `surveyId: string` | `void` | iOS, Android |
| `useWhiskrKitSurvey(surveyId)` | `surveyId: string` | `void` (React hook) | iOS, Android |
| `setAttribute(key, value)` | `key: string`, `value: string \| number \| boolean \| null` | `void` | iOS, Android |
| `setAttributes(attributes)` | `attributes: Record<string, string \| number \| boolean>` | `void` | iOS, Android |
| `removeAttribute(key)` | `key: string` | `void` | iOS, Android |
| `clearAttributes()` | — | `void` | iOS, Android |
| `setTheme(theme)` | `theme: WhiskrKitTheme \| null` | `void` | iOS, Android |
| `onSurveyCompleted(listener)` | `listener: (completion: SurveyCompletion) => void` | `Subscription` | iOS, Android |
| `useSurveyCompleted(listener)` | `listener: (completion: SurveyCompletion) => void` | `void` (React hook) | iOS, Android |

The functions are synchronous. `initialize` must be called before `present`
and `checkAndPresent`; calls made without it are silent no-ops (logged
natively). `useWhiskrKitSurvey` is a React hook: call it inside a component to
run an eligibility check for `surveyId` when that component mounts.

### Attributes

Attach context about the current user or session to every survey response
submitted afterwards, such as the user's plan or an experiment variant. They're
stored with each response; see [Attributes](https://whiskrkit.eu/docs/attributes/) for what to send and what
not. Attributes live in memory only, so set them again at launch.

```ts
import { setAttribute, setAttributes, clearAttributes } from 'react-native-whiskrkit';

setAttribute('plan', 'pro');
setAttribute('sessions', 3);
setAttributes({ tier: 'gold', beta: true }); // merges
setAttribute('plan', null);                  // removes one
clearAttributes();
```

Values are strings, finite numbers or booleans; anything else throws a
`TypeError`. Limits: 20 attributes, keys of 1 to 64 characters, text values up
to 256 characters; the native SDK trims the rest. Do not send personal data
(emails, phone numbers, names, IBANs, card numbers): the server drops it See [Privacy](https://whiskrkit.eu/docs/attributes/#privacy).

### Theming

By default surveys are black and white, and follow the system's light or dark
mode. Use `setTheme` to match your brand:

```ts
import { setTheme } from 'react-native-whiskrkit';

setTheme({
  colors: { accent: '#0066CC' },
  darkColors: { accent: '#4DA3FF' },
  buttonCornerRadius: 12,
  toastCornerRadius: 16,
  fontFamily: 'Raleway',
});

setTheme(null); // back to the default look
```

Every color is optional:

| Color | Used for | When left out |
| --- | --- | --- |
| `accent` | Primary button background | Default |
| `onAccent` | Primary button text | Black or white, whichever is easier to read on a custom `accent` |
| `background` | Sheet, full-screen and toast background | Default |
| `text` | Titles, body text and the secondary button | Default |
| `secondaryText` | Subtitles and descriptions | Default |
| `selection` | Selected multiple-choice options | Same as `accent` |

A color missing from `darkColors` uses its value in `colors`, then the default.
So a color you only set in `colors` is the same in both modes: when you set
`background`, `text` or `secondaryText`, set it in `darkColors` too. Dark mode is the system setting.

On iOS, score buttons, thumbs and the text field use a fixed light or dark look,
whichever suits your `background`. This needs whiskrkit-swift 0.3.2 or later in
your Podfile. Choose a `text` color that is easy to read on your `background`.

Each call replaces the whole theme. Call it before or after `initialize`. The
theme lives in memory only, so set it again at launch. Colors are React Native color strings (`'#0066CC'`, `'rgb(0, 102, 204)'`,
`'tomato'`); `PlatformColor` is not supported. An invalid color, or a radius
that is negative or not finite, throws a `TypeError`.

The colors of stars, thumbs and selected scores can't be changed.

#### Custom fonts

Surveys can use any font that is bundled in your native apps. If you already use
it as the `fontFamily` of a `<Text>`, pass the same name and you are done.
Otherwise, add the font files first:

- **iOS**: add them to the app target in Xcode and list them under *Fonts
  provided by application* (`UIAppFonts`) in `Info.plist`. The name is the font's
  family name, such as `Raleway`.
- **Android**: put them in `android/app/src/main/assets/fonts`. The name is the
  file name without its extension, so name the regular file `Raleway.ttf` and the
  bold one `Raleway_bold.ttf`.
- **Expo**: use the `expo-font` config plugin, which does both when you build.

Rebuild the app after adding a font. A few things to know:

- Include a bold or semibold file for titles on iOS. Without one, they are drawn
  in the regular weight.
- If the app doesn't have the font, a warning goes to the native log and surveys
  keep the system font.
- On iOS, score buttons, thumbs, the text field, small labels and the title bar
  of full-screen surveys keep the system font. On Android the font is used for
  all text.
- Text keeps growing with the user's text size setting.

### Survey completion

`onSurveyCompleted` calls your listener each time the user submits a survey,
with the survey id and the submitted answers:

```ts
import { onSurveyCompleted } from 'react-native-whiskrkit';

const subscription = onSurveyCompleted((completion) => {
  analytics.log('survey_completed', completion.surveyId);
  for (const answer of completion.answers) {
    if (answer.value.type === 'score') {
      console.log(answer.questionId, answer.value.score);
    }
  }
});
// later
subscription.remove();
```

Inside a component, `useSurveyCompleted(listener)` does the same while the
component is mounted.

Each answer has a `questionId`, a `questionType` (`scaleRating`,
`symbolRating`, `thumbsRating`, `textualSurvey` or `multipleChoice`) and a
`value`: `{ type: 'score', score }`, `{ type: 'thumbs', isUp }`,
`{ type: 'text', text }` or `{ type: 'choices', optionIds }`. Unanswered
questions are left out. It fires as soon as the user submits, whether or not
the response reaches the server (a failed submission is queued and retried
natively), never when a survey is dismissed without submitting, and also with
mocked surveys.

## Design notes

**Fire-and-forget, silent failure.** The native WhiskrKit SDKs deliberately
never surface errors to the host app: the SDK
keeps its own record of shown and completed surveys for eligibility and
repeat-policy decisions, and failures (bad API key, unknown survey ID, no
network) simply mean no survey appears. The wrapper mirrors that contract,
so there are no promises to await and no error codes. The one event is
`onSurveyCompleted`, which the native SDKs also expose. When debugging, watch the native logs:
Console.app (subsystem `WhiskrKit`) on iOS, Logcat (tag `WhiskrKit`) on
Android.

**How attachment works.** Native apps attach WhiskrKit with a SwiftUI view
modifier or a Compose host composable. The wrapper does the equivalent
automatically on `initialize`: on iOS it registers your app's window via the
SDK's UIKit attachment point (`WhiskrKit.attach(to:)`), and on Android it
mounts the SDK's `WhiskrKitHost` composable in an overlay over the current
activity. While no survey is on screen the overlay is invisible and passes
all touches through.

## Platform differences

- **Presentation styles**: both platforms render toast (called *banner* in
  the Android SDK), sheet, and fullscreen surveys. The style comes from the
  survey's dashboard configuration, not from the caller.
- **iPad placement (`SheetPlacement` / `ToastPlacement`)**: an iOS-only
  concept controlling where sheet panels and toasts sit on wide screens. The
  wrapper currently leaves the SDK defaults (`bottomCentered`, safe in any
  layout) in place; there is no Android equivalent.
- **Trigger buffering**: on Android, a `present()` fired before the host
  exists is buffered and delivered once it appears; on iOS it is a no-op.
  Calling `initialize` first (which attaches the host) makes this moot.

## Example app

`example/` contains a manual test harness: initialize with mocked surveys,
an editable survey ID with per-style presets, and buttons for both triggers.

```sh
yarn
yarn example ios
yarn example android
```

## License

WhiskrKit is available under the MIT license. See [LICENSE](LICENSE).

---

Made with [create-react-native-library](https://github.com/callstack/react-native-builder-bob)
