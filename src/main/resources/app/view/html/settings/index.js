/**
 * Copyright 2026 yusancky
 * Copyright 2026 li-ziliu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
const form = document.querySelector("form");
const slider = document.getElementById("volume");
const sliderInner = slider.querySelector(".weui-slider__inner");
const sliderTrack = slider.querySelector(".weui-slider__track");
const sliderHandler = slider.querySelector(".weui-slider__handler");
const volumeValue = document.getElementById("volume-value");
const qwqSwitch = document.getElementById("qwq-skin");
const switchBox = qwqSwitch.nextElementSibling;

let volume;

function clampVolume(value) {
  return Math.max(0, Math.min(100, value));
}

function renderVolume() {
  const percent = clampVolume(volume);
  sliderTrack.style.width = percent + "%";
  sliderHandler.style.left = percent + "%";
  volumeValue.textContent = percent + "%";
}

function setVolumeFromClientX(clientX) {
  const rect = sliderInner.getBoundingClientRect();
  if (rect.width === 0) {
    return;
  }
  volume = Math.round(clampVolume(((clientX - rect.left) / rect.width) * 100));
  renderVolume();
}

slider.addEventListener("mousedown", (event) => {
  setVolumeFromClientX(event.clientX);
  const handleMove = (moveEvent) => setVolumeFromClientX(moveEvent.clientX);
  const handleUp = () => {
    document.removeEventListener("mousemove", handleMove);
    document.removeEventListener("mouseup", handleUp);
  };
  document.addEventListener("mousemove", handleMove);
  document.addEventListener("mouseup", handleUp);
  event.preventDefault();
});

function load() {
  const settings = readJson().settings;
  volume = Math.round(settings.volume * 100);
  switchBox.classList.add("no-transition");
  qwqSwitch.checked = settings.useQwqSkin;
  void switchBox.offsetWidth;
  switchBox.classList.remove("no-transition");
  renderVolume();
}

function close() {
  window.settingsBridge.closeSettings();
}

form.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = readJson();
  data.settings = {
    ...data.settings,
    volume: volume / 100,
    useQwqSkin: qwqSwitch.checked,
  };
  writeJson(data);
  close();
});

document
  .getElementById("exit-without-saving")
  .addEventListener("click", close);

document.getElementById("logout").addEventListener("click", () => {
  const data = readJson();
  data.currentUser.username = "";
  writeJson(data);
  close();
});

function init() {
  if (window.jsonBridge) {
    load();
  } else {
    setTimeout(init, 0);
  }
}

init();
