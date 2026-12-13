package tech.techouse.kaibuild.core.data.datasource.remote.request


import android.util.Log
import tech.techouse.kaibuild.core.domain.model.error.AppException


/*
*  IRequestValidation
* contract --> body api key , query client id
*
* */
interface IRequestValidation {
    fun isInitialState(): Boolean
    val remoteMap: RemoteRequest
    fun getRequestContracts(): HashMap<RequestContractType, HashMap<String, Boolean>>

    /** Value rules (format, length) that a presence contract cannot express. Runs after the contract check. */
    fun validateValues() {}

    fun getOptionalKeys(contractType: RequestContractType): Map<String, Any> {
        val requestContract = getRequestContracts()[contractType] ?: emptyMap()
        val requestMap = remoteMap.requestBody + remoteMap.requestQueries + remoteMap.requestHeaders
        return requestContract
            .filterNot { it.value }
            .mapNotNull { entry -> requestMap[entry.key]?.let { entry.key to it } }
            .toMap()
    }

    fun validateRequestContract() {
        val contract = getRequestContracts()

        if (isInitialState()) {
            throwIsInitialStateException()
        }

        val requestMap =
            remoteMap.requestBody +
                    remoteMap.requestQueries +
                    remoteMap.requestHeaders

        if (!isRequestSizeValid(contract, requestMap)) {
            throwWhenMapSizeNotValid()
        }

        validateRemoteRequest(contract, requestMap)
    }

    /** For validateValues(): throws the same exception type as the contract checks. */
    fun failValidation(message: String): Nothing =
        throw AppException.Business.InputValidation(requestClass = this::class, reason = message)

    private fun isRequestSizeValid(
        contract: HashMap<RequestContractType, HashMap<String, Boolean>>,
        requestMap: Map<String, Any>,
    ): Boolean {
        val minExpectedSize = contract.values.sumOf { map -> map.count { it.value } }
        val maxExpectedSize = contract.values.sumOf { it.size }
        return requestMap.size in minExpectedSize..maxExpectedSize
    }

    private fun validateRemoteRequest(
        contractKeys: HashMap<RequestContractType, HashMap<String, Boolean>>,
        requestMap: Map<String, Any>,
    ) {
        contractKeys.forEach { (contractType, keyMap) ->
            keyMap.forEach { (key, isRequired) ->

                if (!isRequired) return@forEach

                if (key !in requestMap) {
                    throwWhenMissingKey(contractType, key)
                }
            }
        }
    }

    fun validate() {
        Log.d("validateValues", "validating in Interface")
        validateRequestContract()
        validateValues()
    }

    private fun throwWhenKeyHasEmptyValue(contractType: RequestContractType, key: String): Nothing =
        failValidation("Your ${contractType.name} Request key: $key has an empty value.")

    private fun throwWhenMissingKey(
        contractType: RequestContractType,
        key: String,
    ): Nothing =
        throw AppException.Programming.InvalidRequestContract(
            requestClass = this::class,
            reason = "Missing required $contractType request key: $key."
        )

    private fun throwWhenMapSizeNotValid(): Nothing =
        failValidation("Your Remote Request does not meet the minimum contract requirements.")

    private fun throwIsInitialStateException(): Nothing =
        failValidation("Your Remote Request is in initial state.")
}