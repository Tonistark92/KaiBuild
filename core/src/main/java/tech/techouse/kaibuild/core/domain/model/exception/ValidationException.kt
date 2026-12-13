package tech.techouse.kaibuild.core.domain.model.exception


sealed class ValidationException : Exception() {
    data object InValidFirstNameException : ValidationException() {
        private fun readResolve(): Any = InValidPhoneException
    }

    data object InValidLastNameException : ValidationException() {
        private fun readResolve(): Any = InValidPhoneException
    }

    data object InValidMiddleNameException : ValidationException() {
        private fun readResolve(): Any = InValidMiddleNameException
    }

    data object InValidPhoneException : ValidationException() {
        private fun readResolve(): Any = InValidPhoneException
    }

    data object InValidWhatsPhoneException : ValidationException() {
        private fun readResolve(): Any = InValidPhoneException
    }

    data object InValidEmailException : ValidationException() {
        private fun readResolve(): Any = InValidPhoneException
    }

    data object InValidPasswordException : ValidationException() {
        private fun readResolve(): Any = InValidPasswordException
    }

    data object InValidConfirmPasswordException : ValidationException() {
        private fun readResolve(): Any = InValidPasswordException
    }

    data object InValidTermsException : ValidationException() {
        private fun readResolve(): Any = InValidPasswordException
    }

    data object InValidCodeException : ValidationException() {
        private fun readResolve(): Any = InValidPasswordException
    }

    data object InValidEmptyNameException : ValidationException() {
        private fun readResolve(): Any = InValidEmptyNameException
    }

    data object InValidNameException : ValidationException() {
        private fun readResolve(): Any = InValidEmptyNameException
    }

    data object InValidAgeException : ValidationException() {
        private fun readResolve(): Any = InValidAgeException
    }

    data object InValidJobException : ValidationException() {
        private fun readResolve(): Any = InValidJobException
    }

    data object InValidCityIdException : ValidationException() {
        private fun readResolve(): Any = InValidCityIdException
    }

    data object InValidLinkedInException : ValidationException() {
        private fun readResolve(): Any = InValidLinkedInException
    }

    data object InValidGraduationYearException : ValidationException() {
        private fun readResolve(): Any = InValidGraduationYearException
    }

    data object InValidPaymentReceiptException : ValidationException() {
        private fun readResolve(): Any = InValidPaymentReceiptException
    }
}