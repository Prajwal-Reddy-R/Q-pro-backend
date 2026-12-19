

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Online Token Booking & Arrival Check-In (/booking)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { tokenApi } from "../api/tokenApi.js";
import { predictionApi } from "../api/predictionApi.js";
import "../dev3.css";

const BookingPage = () => {

    const [searchParams] = useSearchParams();

    const tenantId = Number(searchParams.get("tenantId") || 1);
    const branchId = Number(searchParams.get("branchId") || 1);

    const [serviceId, setServiceId] = useState(1);
    const [serviceCode, setServiceCode] = useState("GEN");
    const [customerId, setCustomerId] = useState(6);
    const [source, setSource] = useState("ONLINE");

    const [token, setToken] = useState(null);
    const [prediction, setPrediction] = useState(null);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);


    // 1. Calculate waiting time
    const refreshWaitingTime = async (tokenId) => {

        try {
            const data = await predictionApi.getEta(
                tokenId,
                tenantId
            );

            setPrediction(data);

        } catch (error) {
            console.error("Unable to calculate waiting time", error);
        }
    };


    // 2. Book a new token
    const handleBooking = async (event) => {

        event.preventDefault();

        setLoading(true);
        setMessage("");
        setError("");

        try {

            const bookingData = {
                tenantId,
                branchId,
                serviceId: Number(serviceId),
                customerId: Number(customerId),
                serviceCode,
                source
            };

            const data = await tokenApi.bookToken(bookingData);

            setToken(data);
            setPrediction(null);
            setMessage("Token booked successfully!");

            await refreshWaitingTime(data.id);

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to book token"
            );

        } finally {
            setLoading(false);
        }
    };


    // 3. Mark customer arrival
    const handleArrival = async () => {

        if (!token) return;

        setLoading(true);
        setError("");
        setMessage("");

        try {

            const data = await tokenApi.markArrival(
                token.id,
                tenantId
            );

            setToken(data);
            setMessage("Arrival marked successfully!");

            await refreshWaitingTime(token.id);

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to mark arrival"
            );

        } finally {
            setLoading(false);
        }
    };


    return (

        <div className="dev3-booking-page">

            <div className="dev3-header">

                <h1>Online Token Booking</h1>

                <p>
                    Book your token and avoid standing
                    in long queues.
                </p>

                <div className="dev3-navigation">

                    <Link to="/recover">
                        Recover Token
                    </Link>

                    <Link to="/queue">
                        Live Queue
                    </Link>

                </div>

            </div>


            {/* Success and error messages */}

            {message && (
                <div className="dev3-success">
                    {message}
                </div>
            )}

            {error && (
                <div className="dev3-error">
                    {error}
                </div>
            )}


            <div className="grid-2">

                {/* Booking Form */}

                <div className="card dev3-booking-card">

                    <h2>Book Your Token</h2>

                    <form onSubmit={handleBooking}>

                        <label>Tenant ID</label>

                        <input
                            className="form-control"
                            type="number"
                            value={tenantId}
                            readOnly
                        />


                        <label>Branch ID</label>

                        <input
                            className="form-control"
                            type="number"
                            value={branchId}
                            readOnly
                        />


                        <label>Service ID</label>

                        <input
                            className="form-control"
                            type="number"
                            min="1"
                            value={serviceId}
                            onChange={(e) =>
                                setServiceId(e.target.value)
                            }
                            required
                        />


                        <label>Service Code</label>

                        <input
                            className="form-control"
                            type="text"
                            value={serviceCode}
                            onChange={(e) =>
                                setServiceCode(e.target.value)
                            }
                            required
                        />


                        <label>Customer ID</label>

                        <input
                            className="form-control"
                            type="number"
                            min="1"
                            value={customerId}
                            onChange={(e) =>
                                setCustomerId(e.target.value)
                            }
                            required
                        />


                        <label>Booking Type</label>

                        <select
                            className="form-control"
                            value={source}
                            onChange={(e) =>
                                setSource(e.target.value)
                            }
                        >

                            <option value="ONLINE">
                                Online
                            </option>

                            <option value="APPOINTMENT">
                                Appointment
                            </option>

                        </select>


                        <button
                            className="btn dev3-primary-btn"
                            type="submit"
                            disabled={loading}
                        >

                            {loading
                                ? "Please wait..."
                                : "Book Token"}

                        </button>

                    </form>

                </div>


                {/* Digital Ticket */}

                <div className="card dev3-ticket-card">

                    <h2>Digital Ticket</h2>

                    {!token ? (

                        <div className="dev3-empty-ticket">

                            <h3>No Token Booked</h3>

                            <p>
                                Book a token to view your
                                digital ticket.
                            </p>

                        </div>

                    ) : (

                        <>

                            <div className="dev3-token-number">

                                <p>Your Token Number</p>

                                <h1>{token.tokenNumber}</h1>

                            </div>


                            <div className="dev3-ticket-details">

                                <p>
                                    <strong>Token ID:</strong>
                                    {" "}{token.id}
                                </p>

                                <p>
                                    <strong>Recovery PIN:</strong>
                                    {" "}{token.recoveryPin}
                                </p>

                                <p>
                                    <strong>Source:</strong>
                                    {" "}{token.source}
                                </p>

                                <p>
                                    <strong>Priority:</strong>
                                    {" "}{token.priorityTier}
                                </p>

                                <p>
                                    <strong>Status:</strong>

                                    <span
                                        className={
                                            `dev3-status ${token.status}`
                                        }
                                    >
                                        {token.status}
                                    </span>

                                </p>

                            </div>


                            {/* Waiting Time Prediction */}

                            {prediction && (

                                <div className="dev3-prediction">

                                    <h3>Estimated Waiting Time</h3>

                                    <h1>
                                        {prediction.predictedWaitMinutes}
                                        {" "}min
                                    </h1>

                                    <p>
                                        Expected Wait:
                                        {" "}
                                        {prediction.windowStartMinutes}
                                        {" - "}
                                        {prediction.windowEndMinutes}
                                        {" "}minutes
                                    </p>

                                    <p>
                                        Confidence:
                                        {" "}
                                        {prediction.confidencePct}%
                                    </p>

                                    <p>
                                        Average Service Time:
                                        {" "}
                                        {prediction.emaServiceMinutes}
                                        {" "}minutes
                                    </p>

                                </div>

                            )}


                            <button
                                className="btn dev3-primary-btn"
                                onClick={handleArrival}
                                disabled={
                                    loading ||
                                    token.status !== "BOOKED"
                                }
                            >

                                {token.status === "BOOKED"
                                    ? "Mark My Arrival"
                                    : "Arrival Check-In Unavailable"}

                            </button>


                            <button
                                className="btn dev3-secondary-btn"
                                onClick={() =>
                                    refreshWaitingTime(token.id)
                                }
                                disabled={loading}
                            >
                                Refresh Waiting Time
                            </button>

                        </>

                    )}

                </div>

            </div>

        </div>

    );
};

export default BookingPage;