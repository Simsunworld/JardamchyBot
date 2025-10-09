#!/bin/bash

# HeadHunterAutoPoster иштетүү скрипти

CLASS_PATH="target/classes:/Users/syimyksuiunbekov/.m2/repository/org/json/json/20210307/json-20210307.jar:/Users/syimyksuiunbekov/.m2/repository/org/jsoup/jsoup/1.15.3/jsoup-1.15.3.jar"
MAIN_CLASS="peaksoft.java15.HeadHunterAutoPoster"

echo "🤖 HeadHunter AutoPoster иштеп жатат..."
java -cp "$CLASS_PATH" "$MAIN_CLASS"
