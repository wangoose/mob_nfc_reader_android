package com.deepfine.home.model

sealed interface HomeIntent {
  data object OnSecondScreenButtonClicked : HomeIntent
}
