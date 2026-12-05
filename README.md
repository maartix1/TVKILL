# TV KILL - Universal IR-Remote

**TV KILL** is a mobile application for Android that enables you to turn off TVs, using your device's built-in IR-blaster.  
The app basically transmits a variety of off-patterns for different TVs successively, which will cause most TVs to power down.

**TV KILL** is available on Google Play and F-Droid  
<a href='https://play.google.com/store/apps/details?id=com.redirectapps.tvkill&utm_source=global_co&utm_medium=prtnr&utm_content=Mar2515&utm_campaign=PartBadge&pcampaignid=MKT-Other-global-all-co-prtnr-py-PartBadge-Mar2515-1'><img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png' height="80"/></a>
<a href="https://f-droid.org/app/com.redirectapps.tvkill">
    <img src="https://f-droid.org/badge/get-it-on.png"
         alt="Get it on F-Droid" height="80">
</a>

## Kotlin migration status

The Preferences activity has been migrated from Java to Kotlin (Preferences.kt). The migration preserves its existing Android preference activity role and resource loading.

Other Java classes have not been migrated in this pass because they are directly involved in selecting or transmitting infrared power commands. This change intentionally does not alter infrared transmission behavior, Android service behavior, permissions, or build-tool versions.

**Build status:** no build or test result is claimed for this documentation update or the earlier Preferences migration. The project still uses its existing legacy Android Gradle Plugin, Gradle wrapper, Kotlin plugin, and Android Support Library versions; compatibility with current Android tooling remains unverified.

## Feedback
If you have any suggestions or questions regarding our app, feel free to contact us!  
contact.redirectapps@gmail.com

You may also use the issues-page to submit bug reports and feature requests:  
https://github.com/42SK/TVKILL/issues
## Contributing
### Adding new patterns
If you can determine the off-pattern for a TV that is not yet supported, it would be great if you would add it to **TV KILL**.  
You can find a detailed explanation on how to add patterns to the application on [this wiki page](https://github.com/42SK/TVKILL/wiki/How-to-add-IR-patterns-to-TV-KILL).
### Translate
Help us to translate **TV KILL** by creating a new [strings.xml file](https://github.com/42SK/TVKILL/blob/master/app/src/main/res/values/strings.xml) for your language.  
We'd also appreciate any translation suggestions for [the app's description on Google Play](https://play.google.com/store/apps/details?id=com.redirectapps.tvkill).

Take a short look at our [contributing guidelines](https://github.com/42SK/TVKILL/blob/master/CONTRIBUTING.md) before opening a pull request.

## Licence
[![GPLv3](https://gnu.org/graphics/gplv3-127x51.png)](https://www.gnu.org/licenses/gpl-3.0.html)  
This application is free (and open source) software.  
Licensed under the GPLv3: http://www.gnu.org/licenses/gpl-3.0.html  
Copyright 2015-2018 Sebastian Kappes  
Copyright 2018 Jonas Lochmann
