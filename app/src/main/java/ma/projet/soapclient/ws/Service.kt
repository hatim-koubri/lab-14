package ma.projet.soapclient.ws

import ma.projet.soapclient.beans.Compte
import ma.projet.soapclient.beans.TypeCompte
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Service {
    private val namespace = "http://ws.soapAcount/"
    private val url = "http://10.0.2.2:8082/services/ws"
    private val methodGetComptes = "getComptes"
    private val methodCreateCompte = "createCompte"
    private val methodDeleteCompte = "deleteCompte"

    fun getComptes(): List<Compte> {
        val request = SoapObject(namespace, methodGetComptes)
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        val comptes = mutableListOf<Compte>()
        try {
            HttpTransportSE(url).call("", envelope)
            val response = envelope.bodyIn as SoapObject
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            for (i in 0 until response.propertyCount) {
                val soapCompte = response.getProperty(i) as SoapObject
                val date = dateFormat.parse(soapCompte.getPropertySafelyAsString("dateCreation")) ?: Date()
                val typeName = soapCompte.getPropertySafelyAsString("type")
                comptes.add(
                    Compte(
                        id = soapCompte.getPropertySafelyAsString("id")?.toLongOrNull(),
                        solde = soapCompte.getPropertySafelyAsString("solde")?.toDoubleOrNull() ?: 0.0,
                        dateCreation = date,
                        type = TypeCompte.valueOf(typeName)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return comptes
    }

    fun createCompte(solde: Double, type: TypeCompte): Boolean {
        val request = SoapObject(namespace, methodCreateCompte).apply {
            addProperty("solde", solde)
            addProperty("type", type.name)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        return try {
            HttpTransportSE(url).call("", envelope)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun deleteCompte(id: Long): Boolean {
        val request = SoapObject(namespace, methodDeleteCompte).apply {
            addProperty("id", id)
        }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11).apply {
            dotNet = false
            setOutputSoapObject(request)
        }
        return try {
            HttpTransportSE(url).call("", envelope)
            envelope.response as Boolean
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
