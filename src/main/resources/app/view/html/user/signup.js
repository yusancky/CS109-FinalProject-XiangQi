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
const signupForm = document.getElementById("signup-form");
const accountCell = document.getElementById("account-cell");
const accountInput = document.getElementById("account");
const accountWarningIcon = document.getElementById("account-warning-icon");
const accountOccupiedWarning = document.getElementById(
  "account-occupied-warning",
);
const passwordInput = document.getElementById("password");
const confirmPasswordInput = document.getElementById("confirm-password");
const confirmPasswordCell = document.getElementById("confirm-password-cell");
const confirmPasswordWarning = document.getElementById(
  "confirm-password-warning",
);
const passwordMismatchTips = document.getElementById(
  "password-mismatch-warning",
);
const signupButton = signupForm.querySelector('[type="submit"]');
const signupScreen = document.getElementById("signup-screen");
const successScreen = document.getElementById("success-screen");

function updateSignupState() {
  const accountAvailable =
    accountInput.value.trim().length === 0 ||
    !Object.hasOwn(readJson().allUsers ?? {}, accountInput.value);
  const passwordsMatch =
    passwordInput.value.length > 0 &&
    passwordInput.value === confirmPasswordInput.value;
  const isValid =
    accountInput.validity.valid &&
    accountInput.value.trim().length > 0 &&
    accountAvailable &&
    passwordsMatch;
  signupButton.disabled = !isValid;
  signupButton.classList.toggle("weui-btn_disabled", !isValid);

  const showAccountWarning =
    accountInput.value.trim().length > 0 && !accountAvailable;
  accountCell.classList.toggle("weui-cell_warn", showAccountWarning);
  accountWarningIcon.hidden = !showAccountWarning;
  accountOccupiedWarning.hidden = !showAccountWarning;

  const showPasswordWarning =
    confirmPasswordInput.value.length > 0 &&
    passwordInput.value !== confirmPasswordInput.value;
  confirmPasswordCell.classList.toggle("weui-cell_warn", showPasswordWarning);
  confirmPasswordWarning.hidden = !showPasswordWarning;
  passwordMismatchTips.hidden = !showPasswordWarning;
}

signupForm.addEventListener("submit", (event) => {
  event.preventDefault();
  signupScreen.hidden = true;
  successScreen.hidden = false;
  const data = readJson();
  data.allUsers ??= {};
  Object.defineProperty(data.allUsers, accountInput.value, {
    value: passwordInput.value,
    enumerable: true,
    writable: true,
    configurable: true,
  });
  data.currentUser = { username: accountInput.value };
  writeJson(data);
});

signupForm.addEventListener("input", updateSignupState);
updateSignupState();
