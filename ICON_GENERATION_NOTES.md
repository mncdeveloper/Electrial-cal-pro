# App Logo Generation Notes

## Current Implementation

The app now includes an adaptive icon setup with:

1. **Foreground**: `res/drawable/ic_launcher_foreground.xml` - Vector drawable with calculator + lightning bolt design
2. **Background**: Deep blue color (`#1A237E`) defined in `colors.xml`
3. **Adaptive Icon**: `res/mipmap-anydpi-v26/ic_launcher.xml` - For Android 8.0+ (API 26+)
4. **Fallback**: `res/drawable/ic_launcher.xml` - Vector drawable for older devices

## Colors Used

- **Background**: `#1A237E` (Deep Blue/Indigo)
- **Foreground Elements**: 
  - White (`#FFFFFF`) - Calculator body
  - Golden Yellow (`#FFE7A900`) - Screen, buttons, lightning bolt
  - Deep Blue (`#1A237E`) - Screen background, lightning bolt on screen

## Generating PNG Icons

For older Android devices (pre-API 26), you need PNG icons in each density folder:

### Option 1: Android Studio (Recommended)

1. Open Android Studio
2. Right-click on `app/src/main/res`
3. Select **New > Image Asset**
4. Choose **Launcher Icons (Adaptive and Legacy)**
5. Use the vector drawable as source
6. Generate icons for all densities

### Option 2: Online Converter

1. Export the vector drawable as SVG
2. Use an online SVG to PNG converter
3. Generate icons at these sizes:
   - `mipmap-mdpi`: 48x48 px
   - `mipmap-hdpi`: 72x72 px
   - `mipmap-xhdpi`: 96x96 px
   - `mipmap-xxhdpi`: 144x144 px
   - `mipmap-xxxhdpi`: 192x192 px

### Option 3: Command Line (ImageMagick)

If you have ImageMagick installed:

```bash
# Convert vector to PNG for each density
convert -background none -density 300 ic_launcher_foreground.svg -resize 48x48 mipmap-mdpi/ic_launcher.png
convert -background none -density 300 ic_launcher_foreground.svg -resize 72x72 mipmap-hdpi/ic_launcher.png
convert -background none -density 300 ic_launcher_foreground.svg -resize 96x96 mipmap-xhdpi/ic_launcher.png
convert -background none -density 300 ic_launcher_foreground.svg -resize 144x144 mipmap-xxhdpi/ic_launcher.png
convert -background none -density 300 ic_launcher_foreground.svg -resize 192x192 mipmap-xxxhdpi/ic_launcher.png
```

## Testing the Icon

1. Build and run the app on a device/emulator
2. Check the launcher icon on the home screen
3. Test on different Android versions:
   - Android 8.0+ (API 26+): Uses adaptive icon
   - Android 7.1 and below: Uses fallback vector drawable

## Customization

To change the icon colors:

1. Edit `res/values/colors.xml`:
   ```xml
   <color name="ic_launcher_background">#YOUR_COLOR</color>
   ```

2. Edit `res/drawable/ic_launcher_foreground.xml`:
   - Change `android:fillColor` attributes

3. Rebuild the app

## Brand Guidelines

- **Primary Color**: Golden Yellow (`#FFE7A900`)
- **Secondary Color**: Deep Blue (`#1A237E`)
- **Accent Color**: White (`#FFFFFF`)
- **Style**: Professional, clean, modern

The icon should be recognizable at small sizes and maintain clarity across all density buckets.
