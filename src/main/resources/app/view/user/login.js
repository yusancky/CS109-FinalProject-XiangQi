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
const loginForm = document.getElementById("login-form");
const accountInput = document.getElementById("account");
const passwordInput = document.getElementById("password");
const loginButton = loginForm.querySelector('[type="submit"]');
const loginScreen = document.getElementById("login-screen");
const successScreen = document.getElementById("success-screen");
const warningScreen = document.getElementById("warning-screen");

function updateLoginButton() {
  const isValid =
    accountInput.validity.valid &&
    accountInput.value.trim().length > 0 &&
    passwordInput.validity.valid;
  loginButton.disabled = !isValid;
  loginButton.classList.toggle("weui-btn_disabled", !isValid);
}

function showScreen(screen) {
  loginScreen.hidden = screen !== loginScreen;
  successScreen.hidden = screen !== successScreen;
  warningScreen.hidden = screen !== warningScreen;
}

loginForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const data = readJson();
  const storedPassword = data.allUsers?.[accountInput.value];
  if (storedPassword === passwordInput.value) {
    showScreen(successScreen);
    data.currentUser = { username: accountInput.value };
    writeJson(data);
  } else {
    showScreen(warningScreen);
  }
});

loginForm.addEventListener("input", updateLoginButton);
updateLoginButton();

document.querySelectorAll("[data-retry-login]").forEach((button) => {
  button.addEventListener("click", () => {
    passwordInput.value = "";
    updateLoginButton();
    showScreen(loginScreen);
    passwordInput.focus();
  });
});
