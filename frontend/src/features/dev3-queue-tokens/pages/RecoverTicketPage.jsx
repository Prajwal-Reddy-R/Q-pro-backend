

// =============================================================================
// DEVELOPER 3 - STARTER PAGE: Recover Digital Ticket (/recover)
// Replace this stub component with your form, state (useState/useEffect), and display cards.
// Shared CSS classes (.card, .btn, .table, .grid-2, .form-control) are in src/styles/main.css.
// =============================================================================
import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { tokenApi } from "../api/tokenApi.js";
import { predictionApi } from "../api/predictionApi.js";
import "../dev3.css";

const RecoverTokenPage = () => {

    const [searchParams] = useSearchParams();

    const tenantId = Number(searchParams.get("tenantId") || 1);
    const branchId = Number(searchParams.get("branchId") || 1);

    const [tokenNumber, setTokenNumber] = useState("");
    const [recoveryPin, setRecoveryPin] = useState("");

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

            setPrediction(null);
            console.error("Unable to calculate waiting time", error);

        }
    };


    // 2. Recover digital ticket
    const handleRecovery = async (event) => {

        event.preventDefault();

        setLoading(true);
        setMessage("");
        setError("");
        setToken(null);
        setPrediction(null);

        try {

            const recoveryData = {
                tenantId,
                branchId,
                tokenNumber: tokenNumber.trim().toUpperCase(),
                recoveryPin: recoveryPin.trim()
            };

            const data = await tokenApi.recoverToken(
                recoveryData
            );

            setToken(data);
            setMessage("Digital ticket recovered successfully!");

            if (
                data.status === "BOOKED" ||
                data.status === "READY"
            ) {
                await refreshWaitingTime(data.id);
            }

        } catch (error) {

            setError(
                error.response?.data?.message ||
                "Unable to recover token. Please verify your details."
            );

        } finally {

            setLoading(false);

        }
    };


    // 3. Mark customer arrival
    const handleArrival = async () => {

        if (!token || token.status !== "BOOKED") return;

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


    // 4. Reset recovery form
    const handleReset = () => {

        setTokenNumber("");
        setRecoveryPin("");
        setToken(null);
        setPrediction(null);
        setMessage("");
        setError("");

    };


    return (

        <div className="dev3-recover-page">

            {/* Page Header */}

            <div className="dev3-header">

                <h1>Recover Digital Ticket</h1>

                <p>
                    Enter your token number and recovery PIN
                    to retrieve your digital ticket.
                </p>

                <div className="dev3-navigation">

                    <Link to={`/booking?tenantId=${tenantId}&branchId=${branchId}`}>
                        Book New Token
                    </Link>

                    <Link to={`/queue?tenantId=${tenantId}&branchId=${branchId}`}>
                        Live Queue
                    </Link>

                </div>

            </div>


            {/* Success Message */}

            {message && (

                <div className="dev3-success">
                    {message}
                </div>

            )}


            {/* Error Message */}

            {error && (

                <div className="dev3-error">
                    {error}
                </div>

            )}


            <div className="grid-2">


                {/* Recovery Form */}

                <div className="card dev3-recover-card">

                    <h2>Find Your Token</h2>

                    <p className="dev3-recover-description">
                        Use the recovery details provided
                        during your token booking.
                    </p>

                    <form onSubmit={handleRecovery}>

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


                        <label>Token Number</label>

                        <input
                            className="form-control"
                            type="text"
                            placeholder="Example: GEN-001"
                            value={tokenNumber}
                            onChange={(e) =>
                                setTokenNumber(e.target.value)
                            }
                            required
                        />


                        <label>Recovery PIN</label>

                        <input
                            className="form-control"
                            type="password"
                            placeholder="Enter your recovery PIN"
                            value={recoveryPin}
                            onChange={(e) =>
                                setRecoveryPin(e.target.value)
                            }
                            required
                        />


                        <button
                            className="btn dev3-primary-btn"
                            type="submit"
                            disabled={loading}
                        >

                            {loading
                                ? "Please wait..."
                                : "Recover Token"}

                        </button>


                        <button
                            className="btn dev3-secondary-btn"
                            type="button"
                            onClick={handleReset}
                            disabled={loading}
                        >
                            Clear Details
                        </button>

                    </form>


                    <div className="dev3-recover-help">

                        <h4>Need Help?</h4>

                        <p>
                            Your recovery PIN was generated
                            when you booked your token.
                            Contact branch staff if you
                            cannot find it.
                        </p>

                    </div>

                </div>


                {/* Recovered Digital Ticket */}

                <div className="card dev3-ticket-card">

                    <h2>Recovered Digital Ticket</h2>

                    {!token ? (

                        <div className="dev3-empty-ticket">

                            <h3>No Ticket Recovered</h3>

                            <p>
                                Enter your token number and
                                recovery PIN to view your ticket.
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
                                    <strong>Service ID:</strong>
                                    {" "}{token.serviceId}
                                </p>

                                <p>
                                    <strong>Counter ID:</strong>
                                    {" "}
                                    {token.counterId ?? "Not Assigned"}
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
                                        className={`dev3-status ${token.status}`}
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


                            {/* Arrival Check-In */}

                            {token.status === "BOOKED" && (

                                <button
                                    className="btn dev3-primary-btn"
                                    onClick={handleArrival}
                                    disabled={loading}
                                >
                                    Mark My Arrival
                                </button>

                            )}


                            {/* Refresh Waiting Time */}

                            {(token.status === "BOOKED" ||
                              token.status === "READY") && (

                                <button
                                    className="btn dev3-secondary-btn"
                                    onClick={async () => {
                                        setLoading(true);

                                        try {
                                            await refreshWaitingTime(token.id);
                                        } finally {
                                            setLoading(false);
                                        }
                                    }}
                                    disabled={loading}
                                >
                                    Refresh Waiting Time
                                </button>

                            )}


                            {/* Completed Token Message */}

                            {token.status === "COMPLETED" && (

                                <div className="dev3-completed-message">

                                    Your service has been
                                    completed successfully.
                                    Thank you for visiting!

                                </div>

                            )}

                        </>

                    )}

                </div>

            </div>

        </div>

    );
};

export default RecoverTokenPage;